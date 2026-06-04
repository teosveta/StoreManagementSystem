package com.store.service;

import com.store.enums.ProductCategory;
import com.store.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pricing Service Tests")
public class PricingServiceTest {

    private PricingService pricingService;

    // Инициализация на PricingService с настройки за тестване
    @BeforeEach
    void setUp() {
        // Надценка: храна 25%, нехранителни 40%
        // Отстъпка: 3 дни, 20%
        pricingService = new PricingService(
                new BigDecimal("25.0"),
                new BigDecimal("40.0"),
                3,
                new BigDecimal("20.0")
        );
    }

    @Test
    @DisplayName("Цена на храна с 25% надценка")
    void testFoodPricing() {
        Product food = new Product("Храна", new BigDecimal("10.00"),
                ProductCategory.FOOD, LocalDate.now().plusDays(10), 5);

        BigDecimal price = pricingService.calculateSellingPrice(food);
        assertEquals(new BigDecimal("12.50"), price); // 10.00 * 1.25
    }

    @Test
    @DisplayName("Цена на нехранителен продукт с 40% надценка")
    void testNonFoodPricing() {
        Product nonFood = new Product("Сапун", new BigDecimal("10.00"),
                ProductCategory.NON_FOOD, 5);

        BigDecimal price = pricingService.calculateSellingPrice(nonFood);
        assertEquals(new BigDecimal("14.00"), price); // 10.00 * 1.40
    }

    @Test
    @DisplayName("Отстъпка за близо изтичащи продукти")
    void testNearExpiryDiscount() {
        Product nearExpiry = new Product("Близо изтичане", new BigDecimal("10.00"),
                ProductCategory.FOOD, LocalDate.now().plusDays(2), 5);

        BigDecimal price = pricingService.calculateSellingPrice(nearExpiry);
        assertEquals(new BigDecimal("10.00"), price); // (10.00 * 1.25) * 0.8
    }
}