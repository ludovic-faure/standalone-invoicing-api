package com.faure.invoicing.controller;

import com.faure.invoicing.domain.ArticleService;
import com.faure.invoicing.domain.ProductNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
class ProductController {

    private final ArticleService articles;

    ProductController(ArticleService articles) {
        this.articles = articles;
    }

    @Operation(summary = "List all products with computed TTC price and tax breakdown")
    @ApiResponse(responseCode = "200", description = "All products")
    @ApiResponse(responseCode = "502", description = "CATALOG_UNAVAILABLE — upstream catalog cannot be reached")
    @GetMapping
    List<ArticleResponse> findAll() {
        return articles.listAll().stream().map(ArticleResponse::from).toList();
    }

    @Operation(summary = "Get a single product by id with computed TTC price and tax breakdown")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(responseCode = "404", description = "PRODUCT_NOT_FOUND — no product with that id")
    @ApiResponse(responseCode = "502", description = "CATALOG_UNAVAILABLE — upstream catalog cannot be reached")
    @GetMapping("/{id}")
    ArticleResponse findById(@PathVariable int id) {
        return ArticleResponse.from(
                articles.findById(id).orElseThrow(() -> new ProductNotFoundException(id)));
    }
}
