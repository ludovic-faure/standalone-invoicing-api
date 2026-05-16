package com.faure.invoicing.controller;

import com.faure.invoicing.domain.Invoice;
import java.math.BigDecimal;
import java.util.List;

public record InvoiceResponse(
        List<InvoiceLineResponse> lines,
        BigDecimal totalNet,
        BigDecimal totalGross,
        List<TaxAmountResponse> totalTaxes) {

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.lines().stream().map(InvoiceLineResponse::from).toList(),
                invoice.totalNet().amount(),
                invoice.totalGross().amount(),
                invoice.totalTaxes().stream().map(TaxAmountResponse::from).toList());
    }
}
