package shopping_app.BackendApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopping_app.BackendApp.models.Order;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomer_Id(Long userId);
    Optional<Order> findByIdAndCustomer_Id(Long id, Long userId);
}
