package com.faure.invoicing.domain;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvoiceService {

    private final ArticleService articles;

    public InvoiceService(ArticleService articles) {
        this.articles = articles;
    }

    public Invoice create(Basket basket) {
        List<BasketLine> resolved = basket.items().stream().map(this::resolveLine).toList();
        return toInvoice(resolved);
    }

    Invoice toInvoice(List<BasketLine> resolved) {
        List<InvoiceLine> lines = resolved.stream().map(this::toInvoiceLine).toList();
        Money totalNet = lines.stream().map(InvoiceLine::lineNet).reduce(Money.zero(), Money::plus);
        Money totalGross = lines.stream().map(InvoiceLine::lineGross).reduce(Money.zero(), Money::plus);
        List<TaxAmount> totalTaxes = aggregateTaxes(lines);
        return new Invoice(lines, totalNet, totalGross, totalTaxes);
    }

    private BasketLine resolveLine(BasketItem item) {
        return articles.findById(item.productId())
                .map(article -> new BasketLine(article, item.quantity()))
                .orElseThrow(() -> new BasketProductNotFoundException(item.productId()));
    }

    private InvoiceLine toInvoiceLine(BasketLine line) {
        int qty = line.quantity();
        Money lineNet = line.article().netPrice().times(qty);
        Money lineGross = line.article().grossPrice().times(qty);
        List<TaxAmount> lineTaxes = line.article().taxBreakdown().stream()
                .map(t -> new TaxAmount(t.code(), t.amount().times(qty)))
                .toList();
        return new InvoiceLine(line.article(), qty, lineNet, lineGross, lineTaxes);
    }

    private List<TaxAmount> aggregateTaxes(List<InvoiceLine> lines) {
        Map<String, Money> totals = new LinkedHashMap<>();
        for (InvoiceLine line : lines) {
            for (TaxAmount tax : line.lineTaxes()) {
                totals.merge(tax.code(), tax.amount(), Money::plus);
            }
        }
        return totals.entrySet().stream()
                .map(e -> new TaxAmount(e.getKey(), e.getValue()))
                .toList();
    }
}
