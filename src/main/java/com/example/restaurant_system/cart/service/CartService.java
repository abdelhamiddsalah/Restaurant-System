package com.example.restaurant_system.cart.service;

import com.example.restaurant_system.cart.dto.*;
import com.example.restaurant_system.cart.entity.Cart;
import com.example.restaurant_system.cart.entity.CartItem;
import com.example.restaurant_system.cart.repository.CartRepository;
import com.example.restaurant_system.exception.BadRequestException;
import com.example.restaurant_system.exception.ResourceNotFoundException;
import com.example.restaurant_system.menu.entity.MenuItem;
import com.example.restaurant_system.menu.repository.MenuItemRepository;
import com.example.restaurant_system.user.entity.User;
import com.example.restaurant_system.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final int MAX_QUANTITY = 50;

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    // ========== عرض السلة ==========

    @Transactional(readOnly = true)
    public CartResponse getCart(String username) {
        User user = findUser(username);
        return cartRepository.findByUserId(user.getId())
                .map(this::toResponse)
                .orElseGet(this::emptyResponse);   // مش بنعمل سلة لمجرد العرض
    }

    // ========== إضافة صنف ==========

    @Transactional
    public CartResponse addItem(String username, AddToCartRequest request) {
        User user = findUser(username);
        MenuItem menuItem = menuItemRepository.findById(request.menuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", request.menuItemId()));

        if (!menuItem.isAvailable()) {
            throw new BadRequestException("'" + menuItem.getName() + "' is currently not available");
        }

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> createCart(user));

        CartItem existing = findCartItem(cart, menuItem.getId());

        if (existing != null) {
            int newQuantity = existing.getQuantity() + request.quantity();
            if (newQuantity > MAX_QUANTITY) {
                throw new BadRequestException("Quantity per item must not exceed " + MAX_QUANTITY);
            }
            existing.setQuantity(newQuantity);   // الكميات بتتجمع
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setMenuItem(menuItem);
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        }

        return toResponse(cartRepository.save(cart));
    }

    // ========== تعديل الكمية ==========

    @Transactional
    public CartResponse updateQuantity(String username, UUID menuItemId, UpdateQuantityRequest request) {
        Cart cart = findCart(username);

        CartItem item = findCartItem(cart, menuItemId);
        if (item == null) {
            throw new ResourceNotFoundException("CartItem", "menuItemId", menuItemId);
        }
        if (!item.getMenuItem().isAvailable()) {
            throw new BadRequestException("'" + item.getMenuItem().getName() + "' is currently not available");
        }

        item.setQuantity(request.quantity());
        return toResponse(cartRepository.save(cart));
    }

    // ========== حذف صنف ==========

    @Transactional
    public CartResponse removeItem(String username, UUID menuItemId) {
        Cart cart = findCart(username);

        boolean removed = cart.getItems().removeIf(i -> i.getMenuItem().getId().equals(menuItemId));
        if (!removed) {
            throw new ResourceNotFoundException("CartItem", "menuItemId", menuItemId);
        }

        return toResponse(cartRepository.save(cart));
    }

    // ========== تفريغ السلة ==========

    @Transactional
    public void clear(String username) {
        User user = findUser(username);
        cartRepository.findByUserId(user.getId()).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }

    // ========== Helpers ==========

    private Cart createCart(User user) {
        Cart cart = new Cart();
        cart.setUser(user);
        return cartRepository.save(cart);
    }

    private Cart findCart(String username) {
        User user = findUser(username);
        return cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "user", username));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    private CartItem findCartItem(Cart cart, UUID menuItemId) {
        return cart.getItems().stream()
                .filter(i -> i.getMenuItem().getId().equals(menuItemId))
                .findFirst()
                .orElse(null);
    }

    private CartResponse emptyResponse() {
        return new CartResponse(List.of(), 0, BigDecimal.ZERO, false);
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> {
                    MenuItem m = i.getMenuItem();
                    return new CartItemResponse(
                            m.getId(),
                            m.getName(),
                            m.getImageUrl(),
                            m.getPrice(),
                            i.getQuantity(),
                            m.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())),
                            m.isAvailable()
                    );
                })
                .toList();

        // الإجمالي للمتاح بس
        BigDecimal total = items.stream()
                .filter(CartItemResponse::available)
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = items.stream()
                .filter(CartItemResponse::available)
                .mapToInt(CartItemResponse::quantity)
                .sum();

        boolean hasUnavailable = items.stream().anyMatch(i -> !i.available());

        return new CartResponse(items, totalItems, total, hasUnavailable);
    }
}