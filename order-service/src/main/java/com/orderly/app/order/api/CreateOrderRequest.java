package com.orderly.app.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull UUID customerId,
        @NotEmpty List<@NotNull @Valid Item> items
        ) {
    public record Item(@NotNull UUID productId, @Positive int quantity) {}
}
