package shopping_app.BackendApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import shopping_app.BackendApp.models.CartItem;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartIdAndProductVariantId(Long cartId, Long productVariantId);
}