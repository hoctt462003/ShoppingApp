package shopping_app.BackendApp.models;

// OrderStatus enum không đổi
public enum OrderStatus {
    PENDING,      // Đơn hàng đang chờ xử lý
    PROCESSING,   // Đơn hàng đang được xử lý
    COMPLETED,    // Đơn hàng đã hoàn thành
    CANCELLED     // Đơn hàng đã bị hủy
}
