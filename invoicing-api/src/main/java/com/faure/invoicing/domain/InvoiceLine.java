package com.faure.invoicing.domain;

import java.util.List;

public record InvoiceLine(
        Article article,
        int quantity,
        Money lineNet,
        Money lineGross,
        List<TaxAmount> lineTaxes) {

    public InvoiceLine {
        lineTaxes = List.copyOf(lineTaxes);
    }
}
