
package in.stonedelivery.auth;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuthUserRepository
        extends MongoRepository<AuthUser, String> {

    boolean existsByEmail(String email);

    Optional<AuthUser> findByEmail(String email);
}
