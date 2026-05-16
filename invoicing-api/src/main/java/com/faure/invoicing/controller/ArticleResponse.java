package com.faure.invoicing.controller;

import com.faure.invoicing.domain.Article;
import java.math.BigDecimal;
import java.util.List;

public record ArticleResponse(
        int id,
        String label,
        String type,
        boolean imported,
        BigDecimal netPrice,
        BigDecimal grossPrice,
        List<TaxAmountResponse> taxBreakdown) {

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(
                article.id(),
                article.label(),
                article.type().name(),
                article.imported(),
                article.netPrice().amount(),
                article.grossPrice().amount(),
                article.taxBreakdown().stream().map(TaxAmountResponse::from).toList());
    }
}
