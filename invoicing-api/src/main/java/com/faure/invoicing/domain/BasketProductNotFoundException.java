package com.faure.invoicing.domain;

public class BasketProductNotFoundException extends RuntimeException {

    private final int productId;

    public BasketProductNotFoundException(int productId) {
        super("Basket references unknown product: " + productId);
        this.productId = productId;
    }

    public int productId() {
        return productId;
    }
}
