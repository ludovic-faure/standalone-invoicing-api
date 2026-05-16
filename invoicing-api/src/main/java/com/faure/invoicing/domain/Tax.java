package com.faure.invoicing.domain;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Predicate;

public enum Tax {

    BOOK_VAT("book_vat", new BigDecimal("0.10"),
            p -> p.type() == ProductType.BOOK),

    DEFAULT_VAT("default_vat", new BigDecimal("0.20"),
            p -> switch (p.type()) {
                case BOOK, FOOD, MEDICATION -> false;
                case OTHER -> true;
            }),

    IMPORT_TAX("import_tax", new BigDecimal("0.05"),
            CatalogProduct::imported);

    private final String code;
    private final BigDecimal rate;
    private final Predicate<CatalogProduct> appliesTo;

    Tax(String code, BigDecimal rate, Predicate<CatalogProduct> appliesTo) {
        this.code = code;
        this.rate = rate;
        this.appliesTo = appliesTo;
    }

    public String code() {
        return code;
    }

    public Optional<TaxAmount> computeFor(CatalogProduct product) {
        if (!appliesTo.test(product)) {
            return Optional.empty();
        }
        return Optional.of(new TaxAmount(code, product.netPrice().times(rate).roundUpToFiveCents()));
    }
}
