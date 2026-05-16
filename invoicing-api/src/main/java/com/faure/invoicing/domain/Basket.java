package com.faure.invoicing.domain;

import java.util.List;

public record Basket(List<BasketItem> items) {

    public Basket {
        items = List.copyOf(items);
    }
}
