package shopping_app.BackendApp.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import shopping_app.BackendApp.models.*;
import shopping_app.BackendApp.payload.request.OrderRequest;
import shopping_app.BackendApp.payload.request.UpdateOrderStatusRequest;
import shopping_app.BackendApp.repositories.OrderRepository;
import shopping_app.BackendApp.repositories.OrderItemRepository;
import shopping_app.BackendApp.repositories.ProductVariantRepository;
import shopping_app.BackendApp.repositories.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final OrderItemRepository orderItemRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, UserRepository userRepository, ProductVariantRepository productVariantRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productVariantRepository = productVariantRepository;
        this.orderItemRepository = orderItemRepository;
    }


    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Order với id = " + id));
    }

    public Order updateOrderStatus(Long id, UpdateOrderStatusRequest updateRequest) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Order với id = " + id));
        try {
            order.setStatus(OrderStatus.valueOf(updateRequest.getStatus().toUpperCase()));
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Lỗi: Trạng thái không hợp lệ!");
        }
    }

    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Lỗi: Không tìm thấy Order với id = " + id);
        }
        orderRepository.deleteById(id);
    }


    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByCustomer_Id(userId);
    }

    public Order getOrderByIdAndUserId(Long id, Long userId) {
        return orderRepository.findByIdAndCustomer_Id(id, userId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy Order với id = " + id + " cho user này."));
    }
}