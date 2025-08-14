package shopping_app.BackendApp.payload.response;

import java.util.List;

public class CartResponse {
    private List<CartItemResponse> items;

    public CartResponse(List<CartItemResponse> items) {
        this.items = items;
    }

    // Getters and setters
    public List<CartItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponse> items) {
        this.items = items;
    }
}