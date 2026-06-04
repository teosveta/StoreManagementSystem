package com.store.model;

import com.store.enums.ProductCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Product {

    private static int idCounter = 0;

    private final int id;
    private final String name;
    private final BigDecimal deliveryPrice;
    private final ProductCategory category;
    private final Optional<LocalDate> expirationDate;
    private int stockQuantity;

    // Конструктор за храна (задължителна дата на годност)
    public Product(String name, BigDecimal deliveryPrice, ProductCategory category,
                   LocalDate expirationDate, int stockQuantity) {
        this.id = ++idCounter;
        this.name = name;
        this.deliveryPrice = deliveryPrice;
        this.category = category;
        this.expirationDate = Optional.ofNullable(expirationDate);
        this.stockQuantity = stockQuantity;
    }

    // Конструктор за нехранителни стоки (без дата на годност)
    public Product(String name, BigDecimal deliveryPrice, ProductCategory category, int stockQuantity) {
        this(name, deliveryPrice, category, null, stockQuantity);
    }

    // Конструктор с ID (за тестове)
    public Product(int id, String name, BigDecimal deliveryPrice, ProductCategory category,
                   LocalDate expirationDate, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.deliveryPrice = deliveryPrice;
        this.category = category;
        this.expirationDate = Optional.ofNullable(expirationDate);
        this.stockQuantity = stockQuantity;

        if (id > idCounter) {
            idCounter = id;
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getDeliveryPrice() {
        return deliveryPrice;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public Optional<LocalDate> getExpirationDate() {
        return expirationDate;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public static int getNextId() {
        return idCounter + 1;
    }

    public static int getCurrentCounter() {
        return idCounter;
    }

    public void reduceStock(int quantity) {
        this.stockQuantity -= quantity;
    }

    public void addStock(int quantity) {
        this.stockQuantity += quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category=%s, price=%.2f, stock=%d, expires=%s}",
                id, name, category.getDisplayName(), deliveryPrice.doubleValue(), stockQuantity,
                expirationDate.map(LocalDate::toString).orElse("No expiry"));
    }
}
