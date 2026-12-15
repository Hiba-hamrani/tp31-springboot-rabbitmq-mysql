package oussama.microservices.messagingconsumer.repository;

import oussama.microservices.messagingconsumer.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acces CRUD a la table user.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
