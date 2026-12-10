package ec.edu.uce.skillcheck.core.attempt.adapter.out.persistence;

import ec.edu.uce.skillcheck.core.attempt.domain.Attempt;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface AttemptJpaRepository extends JpaRepository<Attempt, UUID>, JpaSpecificationExecutor<Attempt> {

    Optional<Attempt> findByUserIdAndIdempotencyKey(String userId, UUID idempotencyKey);

    List<Attempt> findAllByAudioObjectKeyIsNotNullAndExpiresAtBefore(Instant now);
}
