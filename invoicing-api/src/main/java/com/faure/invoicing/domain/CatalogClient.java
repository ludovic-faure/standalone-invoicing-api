package com.faure.invoicing.domain;

import java.util.List;
import java.util.Optional;

public interface CatalogClient {

    List<CatalogProduct> findAll();

    Optional<CatalogProduct> findById(int id);
}
