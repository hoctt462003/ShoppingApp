package shopping_app.BackendApp.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import shopping_app.BackendApp.payload.request.CartItemRequest;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CookieHelper {
    private static final String CART_COOKIE_NAME = "shopping_cart";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Map<Long, Integer> getCartFromCookie(HttpServletRequest request) {
        return Optional.ofNullable(request.getCookies())
                .flatMap(cookies -> Arrays.stream(cookies)
                        .filter(cookie -> CART_COOKIE_NAME.equals(cookie.getName()))
                        .findFirst())
                .flatMap(cookie -> {
                    try {
                        return Optional.of(objectMapper.readValue(cookie.getValue(), new TypeReference<Map<Long, Integer>>() {}));
                    } catch (IOException e) {
                        return Optional.empty();
                    }
                })
                .orElse(new HashMap<>());
    }

    private static void saveCartToCookie(Map<Long, Integer> cart, HttpServletResponse response) {
        try {
            String cartJson = objectMapper.writeValueAsString(cart);
            Cookie cookie = new Cookie(CART_COOKIE_NAME, cartJson);
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setMaxAge(7 * 24 * 60 * 60);
            response.addCookie(cookie);
        } catch (IOException e) {
        }
    }

    public static void addItemToCookieCart(CartItemRequest itemRequest, HttpServletRequest request, HttpServletResponse response) {
        Map<Long, Integer> cart = getCartFromCookie(request);
        cart.merge(itemRequest.getProductVariantId(), itemRequest.getQuantity(), Integer::sum);
        saveCartToCookie(cart, response);
    }

    public static void updateItemInCookieCart(Long productVariantId, int quantity, HttpServletRequest request, HttpServletResponse response) {
        Map<Long, Integer> cart = getCartFromCookie(request);
        if (quantity > 0) {
            cart.put(productVariantId, quantity);
        } else {
            cart.remove(productVariantId);
        }
        saveCartToCookie(cart, response);
    }

    public static void removeItemFromCookieCart(Long productVariantId, HttpServletRequest request, HttpServletResponse response) {
        Map<Long, Integer> cart = getCartFromCookie(request);
        cart.remove(productVariantId);
        saveCartToCookie(cart, response);
    }
}