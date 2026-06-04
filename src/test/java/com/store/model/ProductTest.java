package com.store.model;

import com.store.enums.ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Product Model Tests")
public class ProductTest {

    private Product foodProduct;
    private Product nonFoodProduct;

    // Подготовка на тестови данни преди всеки тест
    @BeforeEach
    void setUp() {
        foodProduct = new Product("Мляко", new BigDecimal("2.50"),
                ProductCategory.FOOD, LocalDate.now().plusDays(5), 50);
        nonFoodProduct = new Product("Шампоан", new BigDecimal("8.00"),
                ProductCategory.NON_FOOD, 20);
    }

    @Test
    @DisplayName("Създаване на хранителен продукт")
    void testFoodProductCreation() {
        assertEquals("Мляко", foodProduct.getName());
        assertEquals(ProductCategory.FOOD, foodProduct.getCategory());
        assertEquals(50, foodProduct.getStockQuantity());
        assertTrue(foodProduct.getExpirationDate().isPresent());
    }

    @Test
    @DisplayName("Създаване на нехранителен продукт")
    void testNonFoodProductCreation() {
        assertEquals("Шампоан", nonFoodProduct.getName());
        assertEquals(ProductCategory.NON_FOOD, nonFoodProduct.getCategory());
        assertFalse(nonFoodProduct.getExpirationDate().isPresent());
    }

    @Test
    @DisplayName("Промяна на наличност")
    void testStockOperations() {
        int initialStock = foodProduct.getStockQuantity();

        foodProduct.reduceStock(10);
        assertEquals(initialStock - 10, foodProduct.getStockQuantity());

        foodProduct.addStock(25);
        assertEquals(initialStock + 15, foodProduct.getStockQuantity());
    }

    @Test
    @DisplayName("Равенство на продукти по ID")
    void testProductEquality() {
        Product product1 = new Product(1, "Тест", new BigDecimal("10.00"),
                ProductCategory.FOOD, LocalDate.now().plusDays(5), 10);
        // Fixed: Use the correct constructor with expiration date (null for non-food)
        Product product2 = new Product(1, "Различно име", new BigDecimal("20.00"),
                ProductCategory.NON_FOOD, null, 5);

        assertEquals(product1, product2); // Същото ID
        assertEquals(product1.hashCode(), product2.hashCode());
    }
}