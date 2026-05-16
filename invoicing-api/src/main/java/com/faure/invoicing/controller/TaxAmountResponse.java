package com.faure.invoicing.controller;

import com.faure.invoicing.domain.TaxAmount;
import java.math.BigDecimal;

public record TaxAmountResponse(String code, BigDecimal amount) {

    public static TaxAmountResponse from(TaxAmount tax) {
        return new TaxAmountResponse(tax.code(), tax.amount().amount());
    }
}
