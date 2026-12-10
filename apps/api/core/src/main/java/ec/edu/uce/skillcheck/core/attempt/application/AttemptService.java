package ec.edu.uce.skillcheck.core.attempt.application;

import ec.edu.uce.skillcheck.core.attempt.application.port.out.AttemptPersistencePort;
import ec.edu.uce.skillcheck.core.attempt.application.port.out.AudioStoragePort;
import ec.edu.uce.skillcheck.core.attempt.application.port.out.ChallengeCatalogPort;
import ec.edu.uce.skillcheck.core.attempt.domain.Attempt;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptAudioUploadedEvent;
import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import ec.edu.uce.skillcheck.core.attempt.domain.AudioFormat;
import ec.edu.uce.skillcheck.core.error.AttemptNotFoundException;
import ec.edu.uce.skillcheck.core.error.AuthenticationRequiredException;
import ec.edu.uce.skillcheck.core.error.InvalidAttemptException;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Application service of the attempt module. It only talks to output ports and the event publisher.
 */
@Service
public class AttemptService {

    private static final Logger log = LoggerFactory.getLogger(AttemptService.class);

    static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    static final int MIN_DURATION_MS = 1_000;
    static final int MAX_DURATION_MS = 180_000;
    private static final int MAX_PAGE_SIZE = 50;

    private final AttemptPersistencePort persistence;
    private final AudioStoragePort audioStorage;
    private final ChallengeCatalogPort challengeCatalog;
    private final ApplicationEventPublisher eventPublisher;
    private final int audioRetentionDays;

    public AttemptService(
            AttemptPersistencePort persistence,
            AudioStoragePort audioStorage,
            ChallengeCatalogPort challengeCatalog,
            ApplicationEventPublisher eventPublisher,
            @Value("${skillcheck.attempts.audio-retention-days:7}") int audioRetentionDays) {
        this.persistence = persistence;
        this.audioStorage = audioStorage;
        this.challengeCatalog = challengeCatalog;
        this.eventPublisher = eventPublisher;
        this.audioRetentionDays = audioRetentionDays;
    }

    /**
     * Creates an attempt. Replaying the same {@code Idempotency-Key} for the same user returns the
     * original attempt with {@code created=false}; the unique constraint protects against races.
     *
     * <p>Deliberately not transactional: each repository call runs in its own transaction, so a
     * duplicate-key failure can be recovered by reading the winner row.</p>
     */
    public CreatedAttempt create(String userId, String challengeId, UUID idempotencyKey) {
        requireUser(userId);
        if (idempotencyKey == null) {
            throw new InvalidAttemptException("Idempotency-Key must be a valid UUID.");
        }
        if (challengeId == null || challengeId.isBlank()) {
            throw new InvalidAttemptException("challengeId is required.");
        }

        var existing = persistence.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            return new CreatedAttempt(existing.get(), false);
        }

        String language = challengeCatalog.findActiveLanguage(challengeId)
                .orElseThrow(() -> new InvalidAttemptException("challengeId is unknown."));
        Attempt attempt = new Attempt(
                userId,
                challengeId,
                language,
                idempotencyKey,
                Instant.now().plus(audioRetentionDays, ChronoUnit.DAYS));

        try {
            return new CreatedAttempt(persistence.save(attempt), true);
        } catch (DataIntegrityViolationException ex) {
            return persistence.findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                    .map(winner -> new CreatedAttempt(winner, false))
                    .orElseThrow(() -> ex);
        }
    }

    @Transactional(readOnly = true)
    public Attempt get(String userId, UUID attemptId) {
        requireUser(userId);
        return requireOwned(userId, attemptId);
    }

    @Transactional(readOnly = true)
    public Page<Attempt> list(
            String userId,
            String challengeId,
            String language,
            AttemptStatus status,
            int page,
            int size) {
        requireUser(userId);
        if (page < 0) {
            throw new InvalidAttemptException("page must be zero or greater.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidAttemptException("size must be between 1 and " + MAX_PAGE_SIZE + ".");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return persistence.findByUserId(userId, challengeId, language, status, pageable);
    }

    /**
     * Stores the audio of a {@code CREATED} attempt and publishes the evaluation event after commit.
     */
    @Transactional
    public Attempt uploadAudio(String userId, UUID attemptId, AudioUploadCommand command) {
        requireUser(userId);
        Attempt attempt = requireOwned(userId, attemptId);
        if (attempt.getStatus() != AttemptStatus.CREATED) {
            throw new InvalidAttemptException("Audio can only be uploaded while the attempt is CREATED.");
        }

        AudioFormat format = validate(command);
        String key = "attempts/" + userId + "/" + attemptId + "." + format.extension();

        try (InputStream content = command.content().open()) {
            audioStorage.store(key, content, command.size());
        } catch (IOException ex) {
            throw new AudioStorageException("The uploaded audio could not be read.", ex);
        }

        attempt.audioUploaded(key, command.durationMs());
        Attempt saved = persistence.save(attempt);
        publishUploadedAfterCommit(attemptId);
        return saved;
    }

    /**
     * Deletes audio whose retention period elapsed. The attempt keeps its metadata and score.
     *
     * @return number of attempts whose audio was removed
     */
    @Transactional
    public int deleteExpiredAudio() {
        int removed = 0;
        for (Attempt attempt : persistence.findWithExpiredAudio(Instant.now())) {
            try {
                audioStorage.delete(attempt.getAudioObjectKey());
            } catch (RuntimeException ex) {
                // Generic message: object keys and file names must never be logged.
                log.warn("Could not delete the audio of one expired attempt; it will be retried.");
                continue;
            }
            attempt.detachAudio();
            persistence.save(attempt);
            removed++;
        }
        return removed;
    }

    private Attempt requireOwned(String userId, UUID attemptId) {
        if (attemptId == null) {
            throw new AttemptNotFoundException("null");
        }
        return persistence.findById(attemptId)
                .filter(attempt -> attempt.getUserId().equals(userId))
                .orElseThrow(() -> new AttemptNotFoundException(attemptId.toString()));
    }

    private static void requireUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new AuthenticationRequiredException();
        }
    }

    private static AudioFormat validate(AudioUploadCommand command) {
        if (command == null || command.size() <= 0) {
            throw new InvalidAttemptException("The audio file is required.");
        }
        if (command.size() > MAX_FILE_BYTES) {
            throw new InvalidAttemptException("The audio file must be 10 MB or smaller.");
        }
        if (command.durationMs() == null) {
            throw new InvalidAttemptException("durationMs is required.");
        }
        if (command.durationMs() < MIN_DURATION_MS || command.durationMs() > MAX_DURATION_MS) {
            throw new InvalidAttemptException("durationMs must be between 1000 and 180000.");
        }

        AudioFormat format = AudioFormat.detect(command.header())
                .orElseThrow(() -> new InvalidAttemptException("Unsupported audio format."));
        if (!format.acceptsContentType(command.contentType())) {
            throw new InvalidAttemptException("The declared Content-Type does not match the audio format.");
        }
        return format;
    }

    private void publishUploadedAfterCommit(UUID attemptId) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eventPublisher.publishEvent(new AttemptAudioUploadedEvent(attemptId));
                }
            });
        } else {
            eventPublisher.publishEvent(new AttemptAudioUploadedEvent(attemptId));
        }
    }
}
