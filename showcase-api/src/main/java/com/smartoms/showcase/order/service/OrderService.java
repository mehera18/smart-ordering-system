package com.smartoms.showcase.order.service;

import com.smartoms.showcase.cart.entity.DemoCartItem;
import com.smartoms.showcase.cart.service.CartService;
import com.smartoms.showcase.order.dto.OrderResponse;
import com.smartoms.showcase.order.dto.PlaceOrderRequest;
import com.smartoms.showcase.order.entity.ShowcaseOrder;
import com.smartoms.showcase.order.entity.ShowcaseOrderLine;
import com.smartoms.showcase.order.repository.ShowcaseOrderRepository;
import com.smartoms.showcase.product.entity.ShowcaseProduct;
import com.smartoms.showcase.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final ShowcaseOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public OrderService(ShowcaseOrderRepository orderRepository, ProductRepository productRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        List<DemoCartItem> cartItems = cartService.findItemsForOrder(request.cartId());
        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Add something to your demo bag before checkout.");
        }

        ShowcaseOrder order = new ShowcaseOrder();
        BigDecimal total = BigDecimal.ZERO;
        for (DemoCartItem cartItem : cartItems) {
            ShowcaseProduct product = productRepository.findLockedById(cartItem.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "A product in this bag is no longer available."));
            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "There is not enough demo stock for " + product.getName() + ". Please update your bag.");
            }
            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            order.addItem(new ShowcaseOrderLine(product.getId(), product.getName(), product.getDescription(),
                    product.getCategory(), product.getPrice(), cartItem.getQuantity(), product.getImageUrl(),
                    product.getImageColor(), product.getRating(), product.getReviewCount()));
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotal(total);
        ShowcaseOrder saved = orderRepository.saveAndFlush(order);
        String reference = saved.getPublicId().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
        saved.setOrderNumber("SMO-" + reference);
        cartService.deleteCartItems(request.cartId());
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(String id) {
        try {
            String publicId = java.util.UUID.fromString(id).toString();
            return orderRepository.findByPublicId(publicId)
                    .map(OrderResponse::from)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demo order not found."));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demo order not found.");
        }
    }
}
