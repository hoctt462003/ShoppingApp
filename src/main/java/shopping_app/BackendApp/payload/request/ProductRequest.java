package shopping_app.BackendApp.payload.request;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public class ProductRequest {
    @NotBlank
    private String name;
    private String description;
    private String imageUrl;
    private Long categoryId;
    private Set<ProductVariantRequest> variants;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Set<ProductVariantRequest> getVariants() {
        return variants;
    }

    public void setVariants(Set<ProductVariantRequest> variants) {
        this.variants = variants;
    }
}