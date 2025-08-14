package shopping_app.BackendApp.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import shopping_app.BackendApp.models.Cart;
import shopping_app.BackendApp.models.CartItem;
import shopping_app.BackendApp.models.ProductVariant;
import shopping_app.BackendApp.models.User;
import shopping_app.BackendApp.payload.request.CartItemRequest;
import shopping_app.BackendApp.repositories.CartItemRepository;
import shopping_app.BackendApp.repositories.CartRepository;
import shopping_app.BackendApp.repositories.ProductVariantRepository;
import shopping_app.BackendApp.repositories.UserRepository;
import java.util.Optional;


@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;

    @Autowired
    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, UserRepository userRepository, ProductVariantRepository productVariantRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productVariantRepository = productVariantRepository;
    }

    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy người dùng."));
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
    }

    public CartItem addItemToCart(Long userId, CartItemRequest itemRequest) {
        Cart cart = getCartByUserId(userId);
        Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductVariantId(cart.getId(), itemRequest.getProductVariantId());

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + itemRequest.getQuantity());
            return cartItemRepository.save(cartItem);
        } else {
            ProductVariant productVariant = productVariantRepository.findById(itemRequest.getProductVariantId())
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy biến thể sản phẩm."));

            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductVariant(productVariant);
            newItem.setQuantity(itemRequest.getQuantity());
            return cartItemRepository.save(newItem);
        }
    }

    public CartItem updateCartItem(Long userId, Long itemId, int quantity) {
        Cart cart = getCartByUserId(userId);
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy sản phẩm trong giỏ hàng."));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Lỗi: Sản phẩm không thuộc giỏ hàng của bạn.");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }

        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }

    public void removeCartItem(Long userId, Long itemId) {
        Cart cart = getCartByUserId(userId);
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy sản phẩm trong giỏ hàng."));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Lỗi: Sản phẩm không thuộc giỏ hàng của bạn.");
        }
        cartItemRepository.delete(cartItem);
    }

    public void clearCart(Long userId) {
        Cart cart = getCartByUserId(userId);
        cartItemRepository.deleteAll(cart.getCartItems());
    }
}