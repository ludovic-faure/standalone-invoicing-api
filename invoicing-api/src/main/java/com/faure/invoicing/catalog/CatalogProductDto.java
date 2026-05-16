package com.faure.invoicing.catalog;

import com.faure.invoicing.domain.CatalogProduct;
import com.faure.invoicing.domain.Money;
import com.faure.invoicing.domain.ProductType;
import java.math.BigDecimal;

public record CatalogProductDto(int id, String label, String type, boolean imported, BigDecimal netPrice) {

    public CatalogProduct toDomain() {
        return new CatalogProduct(id, label, ProductType.valueOf(type), imported, new Money(netPrice));
    }
}
