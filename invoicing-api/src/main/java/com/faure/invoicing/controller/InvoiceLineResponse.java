package com.faure.invoicing.controller;

import com.faure.invoicing.domain.InvoiceLine;
import java.math.BigDecimal;
import java.util.List;

public record InvoiceLineResponse(
        ArticleResponse article,
        int quantity,
        BigDecimal lineNet,
        BigDecimal lineGross,
        List<TaxAmountResponse> lineTaxes) {

    public static InvoiceLineResponse from(InvoiceLine line) {
        return new InvoiceLineResponse(
                ArticleResponse.from(line.article()),
                line.quantity(),
                line.lineNet().amount(),
                line.lineGross().amount(),
                line.lineTaxes().stream().map(TaxAmountResponse::from).toList());
    }
}
