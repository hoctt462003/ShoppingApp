package shopping_app.BackendApp.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import shopping_app.BackendApp.models.Product;
import shopping_app.BackendApp.models.ProductVariant;
import shopping_app.BackendApp.payload.request.ProductRequest;
import shopping_app.BackendApp.payload.request.ProductVariantRequest;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.services.ProductService;
import shopping_app.BackendApp.repositories.ProductVariantRepository;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin/products")
public class ProductController {

    private final ProductService productService;
    private final ProductVariantRepository productVariantRepository;

    @Autowired
    public ProductController(ProductService productService, ProductVariantRepository productVariantRepository) {
        this.productService = productService;
        this.productVariantRepository = productVariantRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<List<Product>>> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            return ResponseEntity.ok(new DataResponse<>(true, products, "Lấy danh sách sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<Product>> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            return ResponseEntity.ok(new DataResponse<>(true, product, "Lấy sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<Product>> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        try {
            Product product = productService.createProduct(productRequest);
            return ResponseEntity.ok(new DataResponse<>(true, product, "Tạo sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<Product>> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest productRequest) {
        try {
            Product updatedProduct = productService.updateProduct(id, productRequest);
            return ResponseEntity.ok(new DataResponse<>(true, updatedProduct, "Cập nhật sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<String>> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/{productId}/variants")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<Set<ProductVariant>>> getProductVariants(@PathVariable Long productId) {
        try {
            Product product = productService.getProductById(productId);
            return ResponseEntity.ok(new DataResponse<>(true, product.getVariants(), "Lấy danh sách biến thể thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @PostMapping("/{productId}/variants")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<ProductVariant>> createProductVariant(@PathVariable Long productId, @Valid @RequestBody ProductVariantRequest variantRequest) {
        try {
            ProductVariant createdVariant = productService.createProductVariant(productId, variantRequest);
            return ResponseEntity.ok(new DataResponse<>(true, createdVariant, "Tạo biến thể sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @PutMapping("/variants/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<ProductVariant>> updateProductVariant(@PathVariable Long id, @Valid @RequestBody ProductVariantRequest variantRequest) {
        try {
            ProductVariant updatedVariant = productService.updateProductVariant(id, variantRequest);
            return ResponseEntity.ok(new DataResponse<>(true, updatedVariant, "Cập nhật biến thể sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @DeleteMapping("/variants/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<String>> deleteProductVariant(@PathVariable Long id) {
        try {
            productVariantRepository.deleteById(id);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa biến thể sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
    @GetMapping("/productdetail/{id}")
    public ResponseEntity<DataResponse<Product>> getProductDetail(@PathVariable Long id) {
        try {
            Product product = productService.getProductDetail(id);
            return ResponseEntity.ok(new DataResponse<>(true, product, "Lấy thông tin chi tiết sản phẩm thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
}