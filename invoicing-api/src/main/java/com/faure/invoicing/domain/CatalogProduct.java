package com.faure.invoicing.domain;

import java.util.Objects;

public record CatalogProduct(int id, String label, ProductType type, boolean imported, Money netPrice) {

    public CatalogProduct {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive: " + id);
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must be non-blank");
        }
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(netPrice, "netPrice");
    }
}
