package ec.edu.uce.skillcheck.core.challenge;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChallengeRepository extends JpaRepository<Challenge, String>, JpaSpecificationExecutor<Challenge> {

    List<Challenge> findAllByOrderByIdAsc();

    List<Challenge> findAllByActiveTrueAndLanguageOrderByIdAsc(String language);
}
