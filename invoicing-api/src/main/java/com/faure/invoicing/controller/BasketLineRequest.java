package com.faure.invoicing.controller;

import com.faure.invoicing.domain.BasketItem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BasketLineRequest(
        @NotNull @Positive Integer productId,
        @NotNull @Positive Integer quantity) {

    public BasketItem toDomain() {
        return new BasketItem(productId, quantity);
    }
}
