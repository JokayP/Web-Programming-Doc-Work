package ec.edu.uce.skillcheck.core.attempt.adapter.in.web;

import ec.edu.uce.skillcheck.core.attempt.domain.Attempt;
import java.time.Instant;
import java.util.UUID;

/**
 * Attempt detail. The audio object key is intentionally not exposed.
 */
public record AttemptResponse(
        UUID id,
        String challengeId,
        String language,
        String status,
        Integer durationMs,
        Instant createdAt,
        Instant updatedAt,
        Instant expiresAt) {

    static AttemptResponse from(Attempt attempt) {
        return new AttemptResponse(
                attempt.getId(),
                attempt.getChallengeId(),
                attempt.getLanguage(),
                attempt.getStatus().name(),
                attempt.getDurationMs(),
                attempt.getCreatedAt(),
                attempt.getUpdatedAt(),
                attempt.getExpiresAt());
    }
}
