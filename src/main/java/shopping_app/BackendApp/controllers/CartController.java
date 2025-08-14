package shopping_app.BackendApp.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import shopping_app.BackendApp.models.CartItem;
import shopping_app.BackendApp.models.ProductVariant;
import shopping_app.BackendApp.payload.request.CartItemRequest;
import shopping_app.BackendApp.payload.response.CartItemResponse;
import shopping_app.BackendApp.payload.response.CartResponse;
import shopping_app.BackendApp.payload.response.DataResponse;
import shopping_app.BackendApp.services.CartService;
import shopping_app.BackendApp.services.ProductService;
import shopping_app.BackendApp.services.UserDetailsImpl;
import shopping_app.BackendApp.utils.CookieHelper;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;

    @Autowired
    public CartController(CartService cartService, ProductService productService) {
        this.cartService = cartService;
        this.productService = productService;
    }

    private Long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            return userDetails.getId();
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<DataResponse> getCart(HttpServletRequest request, HttpServletResponse response) {
        Long userId = getUserId();

        if (userId != null) {
            try {
                Set<CartItem> items = cartService.getCartByUserId(userId).getCartItems();
                List<CartItemResponse> responseItems = items.stream()
                        .map(item -> new CartItemResponse(item.getId(), item.getProductVariant(), item.getQuantity()))
                        .collect(Collectors.toList());
                CartResponse cartResponse = new CartResponse(responseItems);
                return ResponseEntity.ok(new DataResponse<>(true, cartResponse, "Lấy giỏ hàng thành công!"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
            }
        } else {
            try {
                Map<Long, Integer> cookieCart = CookieHelper.getCartFromCookie(request);
                List<CartItemResponse> responseItems = new ArrayList<>();
                for (Map.Entry<Long, Integer> entry : cookieCart.entrySet()) {
                    ProductVariant pv = productService.getProductVariantById(entry.getKey());
                    responseItems.add(new CartItemResponse(null, pv, entry.getValue()));
                }
                CartResponse cartResponse = new CartResponse(responseItems);
                return ResponseEntity.ok(new DataResponse<>(true, cartResponse, "Lấy giỏ hàng từ cookie thành công!"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
            }
        }
    }

    @PostMapping
    public ResponseEntity<DataResponse<String>> addItemToCart(@Valid @RequestBody CartItemRequest itemRequest, HttpServletRequest request, HttpServletResponse response) {
        Long userId = getUserId();

        if (userId != null) {
            try {
                cartService.addItemToCart(userId, itemRequest);
                return ResponseEntity.ok(new DataResponse<>(true, null, "Thêm sản phẩm vào giỏ hàng thành công!"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
            }
        } else {
            CookieHelper.addItemToCookieCart(itemRequest, request, response);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Thêm sản phẩm vào giỏ hàng (cookie) thành công!"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<DataResponse<String>> updateCartItem(@PathVariable Long id, @RequestParam int quantity, HttpServletRequest request, HttpServletResponse response) {
        Long userId = getUserId();

        if (userId != null) {
            try {
                cartService.updateCartItem(userId, id, quantity);
                return ResponseEntity.ok(new DataResponse<>(true, null, "Cập nhật sản phẩm trong giỏ hàng thành công!"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
            }
        } else {
            CookieHelper.updateItemInCookieCart(id, quantity, request, response);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Cập nhật sản phẩm trong giỏ hàng (cookie) thành công!"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DataResponse<String>> removeCartItem(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) {
        Long userId = getUserId();

        if (userId != null) {
            try {
                cartService.removeCartItem(userId, id);
                return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa sản phẩm khỏi giỏ hàng thành công!"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(new DataResponse<>(false, null, e.getMessage()));
            }
        } else {
            CookieHelper.removeItemFromCookieCart(id, request, response);
            return ResponseEntity.ok(new DataResponse<>(true, null, "Xóa sản phẩm khỏi giỏ hàng (cookie) thành công!"));
        }
    }
}