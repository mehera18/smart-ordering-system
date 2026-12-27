package com.smartoms.showcase.cart.controller;

import com.smartoms.showcase.cart.dto.CartItemRequest;
import com.smartoms.showcase.cart.dto.CartQuantityRequest;
import com.smartoms.showcase.cart.dto.CartResponse;
import com.smartoms.showcase.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart/{cartId}")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@PathVariable String cartId) {
        return cartService.getCart(cartId);
    }

    @PostMapping("/items")
    public CartResponse addItem(@PathVariable String cartId, @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(cartId, request);
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateQuantity(@PathVariable String cartId, @PathVariable Long productId,
                                       @Valid @RequestBody CartQuantityRequest request) {
        return cartService.updateQuantity(cartId, productId, request);
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(@PathVariable String cartId, @PathVariable Long productId) {
        return cartService.removeItem(cartId, productId);
    }

    @DeleteMapping
    public CartResponse clearCart(@PathVariable String cartId) {
        return cartService.clearCart(cartId);
    }
}
