package ec.edu.uce.skillcheck.core.evaluation.application.port.out;

import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port of the evaluation engine. It hides the fact that attempts already exist in the
 * attempt module and that scores live in their own table.
 */
public interface EvaluationRepository {

    Optional<AttemptSnapshot> findAttempt(UUID attemptId);

    void updateStatus(UUID attemptId, AttemptStatus status);

    boolean scoreExists(UUID attemptId);

    void saveScore(ScoreRecord score);
}
