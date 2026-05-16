package com.faure.invoicing.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ArticleServiceTest {

    private final ArticleService service = new ArticleService(mock(CatalogClient.class));

    @Test
    void essentialNonImportedProductHasNoTaxes() {
        Article a = service.toArticle(new CatalogProduct(1, "Water", ProductType.FOOD, false, Money.of("1.20")));
        assertThat(a.taxBreakdown()).isEmpty();
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("1.20");
    }

    @Test
    void bookCarriesBookVatOnly() {
        Article a = service.toArticle(new CatalogProduct(3, "Le Petit Prince", ProductType.BOOK, false, Money.of("9.50")));
        assertThat(a.taxBreakdown()).extracting(TaxAmount::code).containsExactly("book_vat");
        assertThat(a.taxBreakdown().getFirst().amount().amount()).isEqualByComparingTo("0.95");
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("10.45");
    }

    @Test
    void otherCarriesDefaultVatOnly() {
        Article a = service.toArticle(new CatalogProduct(7, "Mug", ProductType.OTHER, false, Money.of("5.05")));
        assertThat(a.taxBreakdown()).extracting(TaxAmount::code).containsExactly("default_vat");
        assertThat(a.taxBreakdown().getFirst().amount().amount()).isEqualByComparingTo("1.05");
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("6.10");
    }

    @Test
    void importedOtherCarriesDefaultVatAndImportTax() {
        Article a = service.toArticle(new CatalogProduct(10, "Scotch", ProductType.OTHER, true, Money.of("20.00")));
        assertThat(a.taxBreakdown()).extracting(TaxAmount::code).containsExactly("default_vat", "import_tax");
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("25.00");
    }

    @Test
    void importedEssentialCarriesImportTaxOnly() {
        Article a = service.toArticle(new CatalogProduct(4, "Chocolate", ProductType.FOOD, true, Money.of("19.00")));
        assertThat(a.taxBreakdown()).extracting(TaxAmount::code).containsExactly("import_tax");
        assertThat(a.taxBreakdown().getFirst().amount().amount()).isEqualByComparingTo("0.95");
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("19.95");
    }

    @Test
    void importedBookCarriesBookVatAndImportTax() {
        Article a = service.toArticle(new CatalogProduct(11, "Imported novel", ProductType.BOOK, true, Money.of("20.20")));
        assertThat(a.taxBreakdown()).extracting(TaxAmount::code).containsExactly("book_vat", "import_tax");
        assertThat(a.grossPrice().amount()).isEqualByComparingTo("23.30");
    }
}
