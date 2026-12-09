package ec.edu.uce.skillcheck.core.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserEntitlementRepository extends JpaRepository<UserEntitlement, String> {
}
