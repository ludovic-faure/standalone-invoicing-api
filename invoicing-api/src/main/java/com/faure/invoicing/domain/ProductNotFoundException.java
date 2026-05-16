package com.faure.invoicing.domain;

public class ProductNotFoundException extends RuntimeException {

    private final int productId;

    public ProductNotFoundException(int productId) {
        super("Product not found: " + productId);
        this.productId = productId;
    }

    public int productId() {
        return productId;
    }
}
