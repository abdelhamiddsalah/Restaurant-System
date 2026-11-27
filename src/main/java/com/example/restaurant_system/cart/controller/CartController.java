package com.example.restaurant_system.cart.controller;

import com.example.restaurant_system.cart.dto.AddToCartRequest;
import com.example.restaurant_system.cart.dto.CartResponse;
import com.example.restaurant_system.cart.dto.UpdateQuantityRequest;
import com.example.restaurant_system.cart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(Authentication auth) {
        return ResponseEntity.ok(cartService.getCart(auth.getName()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(Authentication auth,
                                                @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addItem(auth.getName(), request));
    }

    @PutMapping("/items/{menuItemId}")
    public ResponseEntity<CartResponse> updateQuantity(Authentication auth,
                                                       @PathVariable UUID menuItemId,
                                                       @Valid @RequestBody UpdateQuantityRequest request) {
        return ResponseEntity.ok(cartService.updateQuantity(auth.getName(), menuItemId, request));
    }

    @DeleteMapping("/items/{menuItemId}")
    public ResponseEntity<CartResponse> removeItem(Authentication auth,
                                                   @PathVariable UUID menuItemId) {
        return ResponseEntity.ok(cartService.removeItem(auth.getName(), menuItemId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(Authentication auth) {
        cartService.clear(auth.getName());
        return ResponseEntity.noContent().build();
    }
}