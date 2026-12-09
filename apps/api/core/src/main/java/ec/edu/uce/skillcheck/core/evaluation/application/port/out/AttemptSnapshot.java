package ec.edu.uce.skillcheck.core.evaluation.application.port.out;

import ec.edu.uce.skillcheck.core.attempt.domain.AttemptStatus;
import java.util.UUID;

/**
 * Minimal read model of an attempt needed by the evaluation engine.
 */
public record AttemptSnapshot(
        UUID id,
        String userId,
        String language,
        AttemptStatus status,
        String audioObjectKey,
        Integer durationMs) {
}
