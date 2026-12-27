package com.smartoms.showcase.order.dto;

import com.smartoms.showcase.cart.dto.CartItemResponse;
import com.smartoms.showcase.order.entity.ShowcaseOrder;
import com.smartoms.showcase.order.entity.ShowcaseOrderLine;
import com.smartoms.showcase.product.dto.ProductDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String orderNumber,
        String status,
        Instant createdAt,
        List<CartItemResponse> items,
        Integer itemCount,
        BigDecimal total) {

    public static OrderResponse from(ShowcaseOrder order) {
        List<CartItemResponse> items = order.getItems().stream().map(OrderResponse::toCartItem).toList();
        int count = items.stream().mapToInt(CartItemResponse::quantity).sum();
        return new OrderResponse(order.getPublicId(), order.getOrderNumber(), order.getStatus(),
            order.getCreatedAt(), items, count, order.getTotal());
    }

    private static CartItemResponse toCartItem(ShowcaseOrderLine line) {
        ProductDto product = new ProductDto(line.getProductId(), line.getProductName(), line.getDescription(),
                line.getPrice(), 0, line.getCategory(), line.getImageUrl(), line.getImageColor(),
                line.getRating(), line.getReviewCount(), null, false, List.of());
        return new CartItemResponse(product, line.getQuantity(), line.getLineTotal());
    }
}
