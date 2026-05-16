package com.faure.mockcatalog;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
class CatalogController {

    private final ProductStore store;

    CatalogController(ProductStore store) {
        this.store = store;
    }

    @GetMapping
    List<ProductDto> findAll() {
        return store.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductDto> findById(@PathVariable int id) {
        return store.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
