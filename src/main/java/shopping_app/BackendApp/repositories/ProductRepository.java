package shopping_app.BackendApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import shopping_app.BackendApp.models.Category;
import shopping_app.BackendApp.models.Product;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findTop8ByOrderByCreatedAtDesc();

    List<Product> findTop8ByCategoryOrderByCreatedAtDesc(Category category);

    @Query("SELECT p FROM Product p JOIN p.variants pv JOIN OrderItem oi ON oi.productVariant.id = pv.id GROUP BY p ORDER BY SUM(oi.quantity) DESC")
    List<Product> findTop8BestSellingProducts(Pageable pageable);

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.variants WHERE p.id = :id")
    Optional<Product> findByIdWithVariants(@Param("id") Long id);
}
