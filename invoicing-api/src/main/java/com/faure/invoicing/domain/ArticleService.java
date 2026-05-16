package com.faure.invoicing.domain;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    private final CatalogClient catalog;

    public ArticleService(CatalogClient catalog) {
        this.catalog = catalog;
    }

    public List<Article> listAll() {
        return catalog.findAll().stream().map(this::toArticle).toList();
    }

    public Optional<Article> findById(int id) {
        return catalog.findById(id).map(this::toArticle);
    }

    Article toArticle(CatalogProduct product) {
        List<TaxAmount> breakdown = Arrays.stream(Tax.values())
                .flatMap(t -> t.computeFor(product).stream())
                .toList();
        Money gross = breakdown.stream()
                .map(TaxAmount::amount)
                .reduce(product.netPrice(), Money::plus);
        return new Article(
                product.id(),
                product.label(),
                product.type(),
                product.imported(),
                product.netPrice(),
                gross,
                breakdown);
    }
}
