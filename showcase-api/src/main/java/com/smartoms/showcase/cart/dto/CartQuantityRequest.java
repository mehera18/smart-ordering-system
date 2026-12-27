package com.smartoms.showcase.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartQuantityRequest(@NotNull @Positive @Max(10) Integer quantity) {
}
