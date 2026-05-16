package com.faure.invoicing.domain;

import java.util.List;

public record Invoice(
        List<InvoiceLine> lines,
        Money totalNet,
        Money totalGross,
        List<TaxAmount> totalTaxes) {

    public Invoice {
        lines = List.copyOf(lines);
        totalTaxes = List.copyOf(totalTaxes);
    }
}
