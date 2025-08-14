package shopping_app.BackendApp.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import shopping_app.BackendApp.models.Order;
import shopping_app.BackendApp.payload.request.UpdateOrderStatusRequest;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.services.OrderService;
import shopping_app.BackendApp.services.UserDetailsImpl;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<List<Order>>> getAllOrdersForAdmin() {
        try {
            List<Order> orders = orderService.getAllOrders();
            return ResponseEntity.ok(new DataResponse<>(true, orders, "Lấy danh sách tất cả order thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<Order>> getOrderByIdForAdmin(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            return ResponseEntity.ok(new DataResponse<>(true, order, "Lấy order thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @PutMapping("/admin/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<Order>> updateOrderStatusForAdmin(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, request);
            return ResponseEntity.ok(new DataResponse<>(true, updatedOrder, "Cập nhật trạng thái order thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DataResponse<String>> deleteOrderForAdmin(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa order thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<List<Order>>> getMyOrders() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            Long userId = userDetails.getId();
            List<Order> orders = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(new DataResponse<>(true, orders, "Lấy danh sách order của bạn thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }

    @GetMapping("/my-orders/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN') or hasRole('SALE')")
    public ResponseEntity<DataResponse<Order>> getMyOrderById(@PathVariable Long id) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            Long userId = userDetails.getId();
            Order order = orderService.getOrderByIdAndUserId(id, userId);
            return ResponseEntity.ok(new DataResponse<>(true, order, "Lấy order của bạn thành công!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
        }
    }
}