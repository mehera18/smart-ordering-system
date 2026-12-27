package com.smartoms.showcase.cart.service;

import com.smartoms.showcase.cart.dto.CartItemRequest;
import com.smartoms.showcase.cart.dto.CartItemResponse;
import com.smartoms.showcase.cart.dto.CartQuantityRequest;
import com.smartoms.showcase.cart.dto.CartResponse;
import com.smartoms.showcase.cart.entity.DemoCartItem;
import com.smartoms.showcase.cart.repository.CartItemRepository;
import com.smartoms.showcase.product.dto.ProductDto;
import com.smartoms.showcase.product.entity.ShowcaseProduct;
import com.smartoms.showcase.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CartService {

    private static final Pattern CART_ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{8,80}");
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String cartId) {
        validateCartId(cartId);
        List<CartItemResponse> items = cartItemRepository.findByCartIdOrderByIdAsc(cartId).stream()
                .map(this::toResponse)
                .toList();
        int count = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal subtotal = items.stream().map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cartId, items, count, subtotal);
    }

    @Transactional
    public CartResponse addItem(String cartId, CartItemRequest request) {
        validateCartId(cartId);
        ShowcaseProduct product = findProduct(request.productId());
        DemoCartItem item = cartItemRepository.findByCartIdAndProductId(cartId, product.getId())
                .orElseGet(() -> new DemoCartItem(cartId, product.getId(), 0));
        int newQuantity = item.getQuantity() + request.quantity();
        validateStock(product, newQuantity);
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
        return getCart(cartId);
    }

    @Transactional
    public CartResponse updateQuantity(String cartId, Long productId, CartQuantityRequest request) {
        validateCartId(cartId);
        DemoCartItem item = cartItemRepository.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "That item is not in this bag."));
        ShowcaseProduct product = findProduct(productId);
        validateStock(product, request.quantity());
        item.setQuantity(request.quantity());
        return getCart(cartId);
    }

    @Transactional
    public CartResponse removeItem(String cartId, Long productId) {
        validateCartId(cartId);
        cartItemRepository.deleteByCartIdAndProductId(cartId, productId);
        return getCart(cartId);
    }

    @Transactional
    public CartResponse clearCart(String cartId) {
        validateCartId(cartId);
        cartItemRepository.deleteByCartId(cartId);
        return getCart(cartId);
    }

    @Transactional(readOnly = true)
    public List<DemoCartItem> findItemsForOrder(String cartId) {
        validateCartId(cartId);
        return cartItemRepository.findByCartIdOrderByIdAsc(cartId);
    }

    @Transactional
    public void deleteCartItems(String cartId) {
        cartItemRepository.deleteByCartId(cartId);
    }

    private CartItemResponse toResponse(DemoCartItem item) {
        ShowcaseProduct product = findProduct(item.getProductId());
        ProductDto productDto = ProductDto.from(product);
        BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(productDto, item.getQuantity(), lineTotal);
    }

    private ShowcaseProduct findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    private void validateStock(ShowcaseProduct product, int requestedQuantity) {
        if (requestedQuantity > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The demo allows up to 10 of one item per bag.");
        }
        if (requestedQuantity > product.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only " + product.getQuantity() + " of this item are available in the demo.");
        }
    }

    private void validateCartId(String cartId) {
        if (cartId == null || !CART_ID_PATTERN.matcher(cartId).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid demo cart identifier.");
        }
    }
}
