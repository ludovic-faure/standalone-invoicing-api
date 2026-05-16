package com.faure.invoicing.controller;

import com.faure.invoicing.domain.Basket;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record BasketRequest(@NotEmpty @Valid List<BasketLineRequest> lines) {

    public Basket toDomain() {
        return new Basket(lines.stream().map(BasketLineRequest::toDomain).toList());
    }
}
