package com.faure.invoicing.catalog;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

public interface CatalogApi {

    @GetExchange("/products")
    List<CatalogProductDto> findAll();

    @GetExchange("/products/{id}")
    CatalogProductDto findById(@PathVariable int id);
}
