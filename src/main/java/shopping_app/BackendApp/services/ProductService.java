package shopping_app.BackendApp.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import shopping_app.BackendApp.models.Category;
import shopping_app.BackendApp.models.Product;
import shopping_app.BackendApp.models.ProductVariant;
import shopping_app.BackendApp.payload.request.ProductRequest;
import shopping_app.BackendApp.payload.request.ProductVariantRequest;
import shopping_app.BackendApp.repositories.CategoryRepository;
import shopping_app.BackendApp.repositories.ProductRepository;
import shopping_app.BackendApp.repositories.ProductVariantRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public ProductService(ProductRepository productRepository, ProductVariantRepository productVariantRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Product với id = " + id));
    }

    public Product createProduct(ProductRequest productRequest) {
        Product product = new Product();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setImageUrl(productRequest.getImageUrl());

        if (productRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(productRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Category với id = " + productRequest.getCategoryId()));
            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);

        if (productRequest.getVariants() != null) {
            Set<ProductVariant> variants = productRequest.getVariants().stream().map(variantRequest -> {
                ProductVariant variant = new ProductVariant();
                variant.setSize(variantRequest.getSize());
                variant.setColor(variantRequest.getColor());
                variant.setImageUrl(variantRequest.getImageUrl());
                variant.setPrice(variantRequest.getPrice());
                variant.setQuantity(variantRequest.getQuantity());
                variant.setProduct(savedProduct);
                return variant;
            }).collect(Collectors.toSet());
            productVariantRepository.saveAll(variants);
            savedProduct.setVariants(variants);
        }

        return savedProduct;
    }

    public Product updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Product với id = " + id));

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setImageUrl(productRequest.getImageUrl());
        product.setUpdatedAt(LocalDateTime.now());

        if (productRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(productRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Category với id = " + productRequest.getCategoryId()));
            product.setCategory(category);
        }

        if (productRequest.getVariants() != null) {
            productVariantRepository.deleteAll(product.getVariants());

            Set<ProductVariant> newVariants = productRequest.getVariants().stream().map(variantRequest -> {
                ProductVariant variant = new ProductVariant();
                variant.setSize(variantRequest.getSize());
                variant.setColor(variantRequest.getColor());
                variant.setImageUrl(variantRequest.getImageUrl());
                variant.setPrice(variantRequest.getPrice());
                variant.setQuantity(variantRequest.getQuantity());
                variant.setProduct(product);
                return variant;
            }).collect(Collectors.toSet());
            product.setVariants(newVariants);
        }

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public ProductVariant createProductVariant(Long productId, ProductVariantRequest variantRequest) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Product với id = " + productId));

        ProductVariant variant = new ProductVariant();
        variant.setSize(variantRequest.getSize());
        variant.setColor(variantRequest.getColor());
        variant.setImageUrl(variantRequest.getImageUrl());
        variant.setPrice(variantRequest.getPrice());
        variant.setQuantity(variantRequest.getQuantity());
        variant.setProduct(product);

        return productVariantRepository.save(variant);
    }

    public ProductVariant updateProductVariant(Long id, ProductVariantRequest variantRequest) {
        ProductVariant variant = productVariantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy ProductVariant với id = " + id));

        variant.setSize(variantRequest.getSize());
        variant.setColor(variantRequest.getColor());
        variant.setImageUrl(variantRequest.getImageUrl());
        variant.setPrice(variantRequest.getPrice());
        variant.setQuantity(variantRequest.getQuantity());

        return productVariantRepository.save(variant);
    }

    public ProductVariant getProductVariantById(Long id) {
        return productVariantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy biến thể sản phẩm."));
    }

    public List<Product> getBestSellingProducts() {
        Pageable pageable = PageRequest.of(0, 8);
        return productRepository.findTop8BestSellingProducts(pageable);
    }

    public List<Product> getNewestProducts() {
        return productRepository.findTop8ByOrderByCreatedAtDesc();
    }

    public Map<Category, List<Product>> getCategoriesWithNewestProducts() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .collect(Collectors.toMap(
                        category -> category,
                        category -> productRepository.findTop8ByCategoryOrderByCreatedAtDesc(category)
                ));
    }

    public Product getProductDetail(Long id) {
        return productRepository.findByIdWithVariants(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy sản phẩm với id = " + id));
    }
}