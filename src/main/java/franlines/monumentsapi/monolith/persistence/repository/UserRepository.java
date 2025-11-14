package franlines.monumentsapi.monolith.persistence.repository;


import franlines.monumentsapi.monolith.persistence.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByConfirmationToken(String token);
    boolean existsByEmail(String email);

    List<User> findByEnabledFalse();
}