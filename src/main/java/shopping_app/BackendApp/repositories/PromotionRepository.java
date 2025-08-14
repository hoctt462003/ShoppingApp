package shopping_app.BackendApp.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopping_app.BackendApp.models.Promotion;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
}
