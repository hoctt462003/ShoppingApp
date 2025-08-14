package shopping_app.BackendApp.payload.request;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public class OrderRequest {
    @NotNull
    private Long userId;

    private Set<OrderItemRequest> orderItems;

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Set<OrderItemRequest> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(Set<OrderItemRequest> orderItems) {
        this.orderItems = orderItems;
    }
}