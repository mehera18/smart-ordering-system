package com.smartoms.showcase.cart.dto;

import com.smartoms.showcase.product.dto.ProductDto;
import java.math.BigDecimal;

public record CartItemResponse(ProductDto product, Integer quantity, BigDecimal lineTotal) {
}
