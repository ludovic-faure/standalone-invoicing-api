package com.faure.invoicing.domain;

import java.util.List;

public record Article(
        int id,
        String label,
        ProductType type,
        boolean imported,
        Money netPrice,
        Money grossPrice,
        List<TaxAmount> taxBreakdown) {

    public Article {
        taxBreakdown = List.copyOf(taxBreakdown);
    }
}
