package shopping_app.BackendApp.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import shopping_app.BackendApp.models.Category;
import shopping_app.BackendApp.payload.request.CategoryRequest;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.services.CategoryService;
import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    
    public ResponseEntity<DataResponse<List<Category>>> getAllCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(new DataResponse<>(true, categories, "Lấy danh sách categories thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    
    public ResponseEntity<DataResponse<Category>> getCategoryById(@PathVariable Long id) {
        try {
            Category category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(new DataResponse<>(true, category, "Lấy category thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @PostMapping
    
    public ResponseEntity<DataResponse<Category>> createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        try {
            Category category = categoryService.createCategory(categoryRequest);
            return ResponseEntity.ok(new DataResponse<>(true, category, "Tạo category thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    
    public ResponseEntity<DataResponse<Category>> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest categoryRequest) {
        try {
            Category updatedCategory = categoryService.updateCategory(id, categoryRequest);
            return ResponseEntity.ok(new DataResponse<>(true, updatedCategory, "Cập nhật category thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    
    public ResponseEntity<DataResponse<String>> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa category thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
}