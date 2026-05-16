package com.faure.mockcatalog;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class ProductStore {

    private static final String CATALOG_RESOURCE = "catalog.json";

    private final List<ProductDto> products;

    public ProductStore(ObjectMapper mapper) {
        this.products = loadCatalog(mapper);
    }

    public List<ProductDto> findAll() {
        return products;
    }

    public Optional<ProductDto> findById(int id) {
        return products.stream().filter(p -> p.id() == id).findFirst();
    }

    private static List<ProductDto> loadCatalog(ObjectMapper mapper) {
        try (InputStream in = new ClassPathResource(CATALOG_RESOURCE).getInputStream()) {
            return mapper.readValue(in, new TypeReference<>() {});
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + CATALOG_RESOURCE, ex);
        }
    }
}
