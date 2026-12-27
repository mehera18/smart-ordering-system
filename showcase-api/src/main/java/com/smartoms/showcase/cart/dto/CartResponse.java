package com.smartoms.showcase.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(String cartId, List<CartItemResponse> items, Integer itemCount, BigDecimal subtotal) {
}
