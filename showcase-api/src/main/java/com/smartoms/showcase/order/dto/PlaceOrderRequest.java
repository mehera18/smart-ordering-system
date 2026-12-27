package com.smartoms.showcase.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PlaceOrderRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{8,80}") String cartId) {
}
