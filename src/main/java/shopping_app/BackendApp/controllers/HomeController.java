package shopping_app.BackendApp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import shopping_app.BackendApp.models.Category;
import shopping_app.BackendApp.models.Product;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.services.ProductService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final ProductService productService;

    @Autowired
    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/best-sellers")
    public ResponseEntity<DataResponse<List<Product>>> getBestSellingProducts() {
        try {
            List<Product> products = productService.getBestSellingProducts();
            return ResponseEntity.ok(new DataResponse<>(true, products, "Lấy 8 sản phẩm bán chạy nhất thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, "Lỗi khi lấy sản phẩm bán chạy nhất: " + e.getMessage()));
        }
    }

    @GetMapping("/newest-products")
    public ResponseEntity<DataResponse<List<Product>>> getNewestProducts() {
        try {
            List<Product> products = productService.getNewestProducts();
            return ResponseEntity.ok(new DataResponse<>(true, products, "Lấy 8 sản phẩm mới nhất thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, "Lỗi khi lấy sản phẩm mới nhất: " + e.getMessage()));
        }
    }

    @GetMapping("/categories-with-newest-products")
    public ResponseEntity<DataResponse<Map<Category, List<Product>>>> getCategoriesWithNewestProducts() {
        try {
            Map<Category, List<Product>> data = productService.getCategoriesWithNewestProducts();
            return ResponseEntity.ok(new DataResponse<>(true, data, "Lấy danh mục kèm sản phẩm mới nhất thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, "Lỗi khi lấy danh mục sản phẩm: " + e.getMessage()));
        }
    }
}
