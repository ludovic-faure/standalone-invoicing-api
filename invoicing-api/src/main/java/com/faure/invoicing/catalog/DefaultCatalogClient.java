package com.faure.invoicing.catalog;

import com.faure.invoicing.domain.CatalogClient;
import com.faure.invoicing.domain.CatalogProduct;
import com.faure.invoicing.domain.CatalogUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

@Component
public class DefaultCatalogClient implements CatalogClient {

    private final CatalogApi api;

    public DefaultCatalogClient(CatalogApi api) {
        this.api = api;
    }

    @Override
    public List<CatalogProduct> findAll() {
        try {
            return api.findAll().stream().map(CatalogProductDto::toDomain).toList();
        } catch (RestClientException ex) {
            throw new CatalogUnavailableException("Failed to fetch products from catalog", ex);
        }
    }

    @Override
    public Optional<CatalogProduct> findById(int id) {
        try {
            CatalogProductDto dto = api.findById(id);
            return Optional.ofNullable(dto).map(CatalogProductDto::toDomain);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw new CatalogUnavailableException("Catalog returned client error for id=" + id, ex);
        } catch (RestClientException ex) {
            throw new CatalogUnavailableException("Failed to fetch product id=" + id, ex);
        }
    }
}
