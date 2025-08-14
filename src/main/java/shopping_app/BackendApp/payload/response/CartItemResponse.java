package shopping_app.BackendApp.payload.response;

import shopping_app.BackendApp.models.ProductVariant;

public class CartItemResponse {
    private Long id;
    private ProductVariant productVariant;
    private int quantity;

    public CartItemResponse(Long id, ProductVariant productVariant, int quantity) {
        this.id = id;
        this.productVariant = productVariant;
        this.quantity = quantity;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProductVariant getProductVariant() {
        return productVariant;
    }

    public void setProductVariant(ProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}