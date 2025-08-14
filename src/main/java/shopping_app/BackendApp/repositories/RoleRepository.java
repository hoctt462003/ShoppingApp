package shopping_app.BackendApp.repositories;
import shopping_app.BackendApp.models.ERole;
import shopping_app.BackendApp.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(ERole name);
}
