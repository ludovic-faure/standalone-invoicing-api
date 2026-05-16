package com.faure.invoicing.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class InvoiceServiceTest {

    private final CatalogClient catalog = mock(CatalogClient.class);
    private final ArticleService articles = new ArticleService(catalog);
    private final InvoiceService invoices = new InvoiceService(articles);

    private Article article(int id, String label, ProductType type, boolean imported, String net) {
        return articles.toArticle(new CatalogProduct(id, label, type, imported, Money.of(net)));
    }

    @Test
    void singleLineSingleQuantity() {
        List<BasketLine> resolved = List.of(
                new BasketLine(article(3, "Le Petit Prince", ProductType.BOOK, false, "9.50"), 1));

        Invoice invoice = invoices.toInvoice(resolved);

        assertThat(invoice.lines()).hasSize(1);
        InvoiceLine line = invoice.lines().getFirst();
        assertThat(line.lineNet().amount()).isEqualByComparingTo("9.50");
        assertThat(line.lineGross().amount()).isEqualByComparingTo("10.45");
        assertThat(line.lineTaxes()).extracting(TaxAmount::code).containsExactly("book_vat");
        assertThat(line.lineTaxes().getFirst().amount().amount()).isEqualByComparingTo("0.95");

        assertThat(invoice.totalNet().amount()).isEqualByComparingTo("9.50");
        assertThat(invoice.totalGross().amount()).isEqualByComparingTo("10.45");
        assertThat(invoice.totalTaxes()).extracting(TaxAmount::code).containsExactly("book_vat");
        assertThat(invoice.totalTaxes().getFirst().amount().amount()).isEqualByComparingTo("0.95");
    }

    @Test
    void multipleQuantityMultipliesPerLine() {
        List<BasketLine> resolved = List.of(
                new BasketLine(article(3, "Le Petit Prince", ProductType.BOOK, false, "9.50"), 2));

        Invoice invoice = invoices.toInvoice(resolved);

        InvoiceLine line = invoice.lines().getFirst();
        assertThat(line.lineNet().amount()).isEqualByComparingTo("19.00");
        assertThat(line.lineGross().amount()).isEqualByComparingTo("20.90");
        assertThat(line.lineTaxes().getFirst().amount().amount()).isEqualByComparingTo("1.90");

        assertThat(invoice.totalGross().amount()).isEqualByComparingTo("20.90");
    }

    @Test
    void aggregatesTotalTaxesByCodeAcrossLines() {
        List<BasketLine> resolved = List.of(
                new BasketLine(article(10, "Scotch", ProductType.OTHER, true, "20.00"), 1),
                new BasketLine(article(7, "Mug", ProductType.OTHER, false, "5.05"), 1),
                new BasketLine(article(1, "Water", ProductType.FOOD, false, "1.20"), 3));

        Invoice invoice = invoices.toInvoice(resolved);

        assertThat(invoice.totalNet().amount()).isEqualByComparingTo("28.65");
        assertThat(invoice.totalGross().amount()).isEqualByComparingTo("34.70");
        assertThat(invoice.totalTaxes()).extracting(TaxAmount::code)
                .containsExactly("default_vat", "import_tax");
        assertThat(invoice.totalTaxes().get(0).amount().amount()).isEqualByComparingTo("5.05");
        assertThat(invoice.totalTaxes().get(1).amount().amount()).isEqualByComparingTo("1.00");
    }
}
