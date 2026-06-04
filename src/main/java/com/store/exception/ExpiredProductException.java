package com.store.exception;

public class ExpiredProductException extends Exception {
    private final String productName;

    public ExpiredProductException(String productName) {
        super("Не може да се продаде просрочен продукт: " + productName);
        this.productName = productName;
    }

    public String getProductName() {
        return productName;
    }
}