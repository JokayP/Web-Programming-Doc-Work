package ec.edu.uce.skillcheck.core.evaluation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.uce.skillcheck.core.attempt.domain.AttemptAudioUploadedEvent;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatusChangedEvent;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.AttemptSnapshot;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.ClarityEvaluatorPort;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.EvaluationRepository;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.ScoreRecord;
import ec.edu.uce.skillcheck.core.evaluation.application.port.out.SpeechToTextPort;
import ec.edu.uce.skillcheck.core.evaluation.domain.ClarityResult;
import ec.edu.uce.skillcheck.core.evaluation.domain.FillerDetector;
import ec.edu.uce.skillcheck.core.evaluation.domain.SpeechRank;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;

class EvaluationServiceTest {

    private static final String TWENTY_FIVE_WORDS =
            String.join(" ", Collections.nCopies(25, "palabra"));

    private final EvaluationRepository repository = mock(EvaluationRepository.class);
    private final SpeechToTextPort speechToText = mock(SpeechToTextPort.class);
    private final ClarityEvaluatorPort clarityEvaluator = mock(ClarityEvaluatorPort.class);
    private final TipSelector tipSelector = new TipSelector();
    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
    private final EvaluationService service = new EvaluationService(
            repository, speechToText, clarityEvaluator, new FillerDetector(), tipSelector, publisher);

    private static AttemptSnapshot uploaded(UUID id) {
        return new AttemptSnapshot(
                id, "user-1", "ES", AttemptStatus.UPLOADED,
                "attempts/user-1/audio.webm", 75_000);
    }

    private static SpeechToTextPort.SpeechToTextResult goodTranscription() {
        return new SpeechToTextPort.SpeechToTextResult(TWENTY_FIVE_WORDS, 0.92, 25, "fake");
    }

    @Test
    void scoresAGoodAudioAndPublishesEveryTransition() {
        UUID id = UUID.randomUUID();
        when(repository.scoreExists(id)).thenReturn(false);
        when(repository.findAttempt(id)).thenReturn(Optional.of(uploaded(id)));
        when(speechToText.transcribe("attempts/user-1/audio.webm", "ES")).thenReturn(goodTranscription());
        when(clarityEvaluator.evaluate(TWENTY_FIVE_WORDS))
                .thenReturn(new ClarityResult(1.0, 1.0, 0.0, List.of()));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        InOrder order = inOrder(repository);
        order.verify(repository).updateStatus(id, AttemptStatus.PROCESSING);
        order.verify(repository).saveScore(any(ScoreRecord.class));
        order.verify(repository).updateStatus(id, AttemptStatus.SCORED);

        verify(publisher).publishEvent(
                new AttemptStatusChangedEvent(id, "user-1", AttemptStatus.PROCESSING, 50));
        verify(publisher).publishEvent(
                new AttemptStatusChangedEvent(id, "user-1", AttemptStatus.SCORED, 100));

        ArgumentCaptor<ScoreRecord> score = ArgumentCaptor.forClass(ScoreRecord.class);
        verify(repository).saveScore(score.capture());
        assertThat(score.getValue().durationScore()).isEqualTo(100);
        assertThat(score.getValue().fillerScore()).isEqualTo(100);
        assertThat(score.getValue().clarityScore()).isEqualTo(75);
        assertThat(score.getValue().total()).isEqualTo(93);
        assertThat(score.getValue().rank()).isEqualTo(SpeechRank.DIAMOND);
        assertThat(score.getValue().wordCount()).isEqualTo(25);
        assertThat(score.getValue().sttMethod()).isEqualTo("fake");
        assertThat(score.getValue().llmMethod()).isEqualTo("rule-based");
        assertThat(score.getValue().promptVersion()).isEqualTo("v1");
        assertThat(score.getValue().rubricVersion()).isEqualTo("2026-12-08");
        assertThat(score.getValue().tip()).isNotBlank();
    }

    @Test
    void lowConfidenceRequiresReviewWithoutStoringAScore() {
        UUID id = UUID.randomUUID();
        when(repository.findAttempt(id)).thenReturn(Optional.of(uploaded(id)));
        when(speechToText.transcribe(any(), any())).thenReturn(
                new SpeechToTextPort.SpeechToTextResult(TWENTY_FIVE_WORDS, 0.5, 25, "fake"));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository).updateStatus(id, AttemptStatus.PROCESSING);
        verify(repository).updateStatus(id, AttemptStatus.REVIEW_REQUIRED);
        verify(repository, never()).saveScore(any());
        verify(clarityEvaluator, never()).evaluate(any());
    }

    @Test
    void fewerThanTwentyWordsRequiresReview() {
        UUID id = UUID.randomUUID();
        when(repository.findAttempt(id)).thenReturn(Optional.of(uploaded(id)));
        when(speechToText.transcribe(any(), any())).thenReturn(
                new SpeechToTextPort.SpeechToTextResult("muy corto", 0.9, 2, "fake"));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository).updateStatus(id, AttemptStatus.REVIEW_REQUIRED);
        verify(repository, never()).saveScore(any());
    }

    @Test
    void providerFailureMarksFailedWithoutInventingAScore() {
        UUID id = UUID.randomUUID();
        when(repository.findAttempt(id)).thenReturn(Optional.of(uploaded(id)));
        when(speechToText.transcribe(any(), any())).thenThrow(new IllegalStateException("provider down"));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository).updateStatus(id, AttemptStatus.PROCESSING);
        verify(repository).updateStatus(id, AttemptStatus.FAILED);
        verify(repository, never()).saveScore(any());
    }

    @Test
    void reprocessingAnAlreadyScoredAttemptIsANoOp() {
        UUID id = UUID.randomUUID();
        when(repository.scoreExists(id)).thenReturn(true);

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository, never()).findAttempt(any());
        verify(repository, never()).updateStatus(any(), any());
        verifyNoInteractions(speechToText);
    }

    @Test
    void ignoresAttemptsThatAreNotUploadedOrProcessing() {
        UUID id = UUID.randomUUID();
        AttemptSnapshot scored = new AttemptSnapshot(
                id, "user-1", "ES", AttemptStatus.SCORED,
                "attempts/user-1/audio.webm", 75_000);
        when(repository.findAttempt(id)).thenReturn(Optional.of(scored));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository, never()).updateStatus(any(), any());
        verifyNoInteractions(speechToText);
    }

    @Test
    void missingAudioMetadataMarksFailed() {
        UUID id = UUID.randomUUID();
        AttemptSnapshot withoutAudio = new AttemptSnapshot(
                id, "user-1", "ES", AttemptStatus.UPLOADED, null, null);
        when(repository.findAttempt(id)).thenReturn(Optional.of(withoutAudio));

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository).updateStatus(id, AttemptStatus.FAILED);
        verify(repository, never()).saveScore(any());
        verifyNoInteractions(speechToText);
    }

    @Test
    void rejectsAnUnknownAttempt() {
        UUID id = UUID.randomUUID();
        when(repository.findAttempt(id)).thenReturn(Optional.empty());

        service.onAudioUploaded(new AttemptAudioUploadedEvent(id));

        verify(repository, never()).updateStatus(any(), any());
        verifyNoInteractions(speechToText);
    }
}
