package com.faure.invoicing.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class TaxTest {

    private static CatalogProduct product(ProductType type, boolean imported, String netPrice) {
        return new CatalogProduct(1, "x", type, imported, Money.of(netPrice));
    }

    @ParameterizedTest(name = "book_vat({0}) = {1}")
    @CsvSource({
            "9.50,  0.95",
            "9.90,  1.00",
            "10.00, 1.00",
            "10.10, 1.05",
            "10.20, 1.05",
            "20.20, 2.05"
    })
    void bookVatRoundsUpPerEnonce(String netPrice, String expectedTax) {
        TaxAmount tax = Tax.BOOK_VAT.computeFor(product(ProductType.BOOK, false, netPrice)).orElseThrow();
        assertThat(tax.amount().amount()).isEqualByComparingTo(expectedTax);
    }

    @ParameterizedTest(name = "default_vat({0}) = {1}")
    @CsvSource({
            "5.00,  1.00",
            "5.05,  1.05",
            "5.10,  1.05",
            "20.00, 4.00",
            "20.40, 4.10"
    })
    void defaultVatRoundsUpPerEnonce(String netPrice, String expectedTax) {
        TaxAmount tax = Tax.DEFAULT_VAT.computeFor(product(ProductType.OTHER, false, netPrice)).orElseThrow();
        assertThat(tax.amount().amount()).isEqualByComparingTo(expectedTax);
    }

    @ParameterizedTest(name = "import_tax({0}) = {1}")
    @CsvSource({
            "19.00, 0.95",
            "19.80, 1.00",
            "20.00, 1.00",
            "20.20, 1.05",
            "20.40, 1.05"
    })
    void importTaxRoundsUpPerEnonce(String netPrice, String expectedTax) {
        TaxAmount tax = Tax.IMPORT_TAX.computeFor(product(ProductType.OTHER, true, netPrice)).orElseThrow();
        assertThat(tax.amount().amount()).isEqualByComparingTo(expectedTax);
    }
}
