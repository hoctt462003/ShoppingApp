package shopping_app.BackendApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_app.BackendApp.models.Cart;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserId(Long userId);
}