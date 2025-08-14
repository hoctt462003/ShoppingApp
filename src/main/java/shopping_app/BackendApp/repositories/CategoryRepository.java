package shopping_app.BackendApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopping_app.BackendApp.models.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long> {
}
