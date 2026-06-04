package com.store.service;

import com.store.enums.ProductCategory;
import com.store.exception.ExpiredProductException;
import com.store.exception.InsufficientPaymentException;
import com.store.exception.InsufficientStockException;
import com.store.model.Cashier;
import com.store.model.Product;
import com.store.model.Receipt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Store Service Tests")
public class StoreServiceTest {

    private StoreService storeService;
    private Product validProduct;
    private Product expiredProduct;
    private Product lowStockProduct;
    private Cashier cashier;

    // Настройка на магазин с тестови продукти и касиер
    @BeforeEach
    void setUp() {
        storeService = new StoreService(
                new BigDecimal("25.0"), // храна надценка
                new BigDecimal("40.0"), // нехранителни надценка
                3, // дни за близо изтичане
                new BigDecimal("20.0") // отстъпка
        );

        validProduct = new Product("Валиден продукт", new BigDecimal("10.00"),
                ProductCategory.FOOD, LocalDate.now().plusDays(10), 50);
        expiredProduct = new Product("Изтекъл продукт", new BigDecimal("5.00"),
                ProductCategory.FOOD, LocalDate.now().minusDays(1), 30);
        lowStockProduct = new Product("Малко наличност", new BigDecimal("8.00"),
                ProductCategory.FOOD, LocalDate.now().plusDays(5), 2);
        cashier = new Cashier(1, "Иван Петров", new BigDecimal("2500.00"));

        storeService.addProduct(validProduct);
        storeService.addProduct(expiredProduct);
        storeService.addProduct(lowStockProduct);
        storeService.addCashier(cashier);
    }

    @Test
    @DisplayName("Успешно добавяне на продукт")
    void testAddProduct() {
        Product retrieved = storeService.getProduct(validProduct.getId());
        assertNotNull(retrieved);
        assertEquals("Валиден продукт", retrieved.getName());
    }

    @Test
    @DisplayName("Успешна продажба")
    void testSuccessfulSale() throws Exception {
        Map<Integer, Integer> order = new HashMap<>();
        order.put(validProduct.getId(), 5);

        int initialStock = validProduct.getStockQuantity();
        Receipt receipt = storeService.processSale(cashier.getId(), order, new BigDecimal("100.00"));

        assertNotNull(receipt);
        assertEquals(cashier, receipt.getCashier());
        assertEquals(initialStock - 5, validProduct.getStockQuantity());
    }

    @Test
    @DisplayName("Изключение при недостатъчна наличност")
    void testInsufficientStock() {
        Map<Integer, Integer> order = new HashMap<>();
        order.put(lowStockProduct.getId(), 10); // искаме 10, има само 2

        InsufficientStockException exception = assertThrows(
                InsufficientStockException.class,
                () -> storeService.processSale(cashier.getId(), order, new BigDecimal("100.00"))
        );

        assertEquals("Малко наличност", exception.getProductName());
        assertEquals(10, exception.getRequestedQuantity());
        assertEquals(2, exception.getAvailableQuantity());
    }

    @Test
    @DisplayName("Изключение при изтекъл продукт")
    void testExpiredProduct() {
        Map<Integer, Integer> order = new HashMap<>();
        order.put(expiredProduct.getId(), 1);

        ExpiredProductException exception = assertThrows(
                ExpiredProductException.class,
                () -> storeService.processSale(cashier.getId(), order, new BigDecimal("50.00"))
        );

        assertEquals("Изтекъл продукт", exception.getProductName());
    }

    @Test
    @DisplayName("Изключение при недостатъчно плащане")
    void testInsufficientPayment() {
        Map<Integer, Integer> order = new HashMap<>();
        order.put(validProduct.getId(), 1);

        InsufficientPaymentException exception = assertThrows(
                InsufficientPaymentException.class,
                () -> storeService.processSale(cashier.getId(), order, new BigDecimal("5.00"))
        );

        assertTrue(exception.getRequiredAmount().compareTo(new BigDecimal("5.00")) > 0);
    }

    @Test
    @DisplayName("Филтриране на продукти по категория")
    void testFilterByCategory() {
        Product nonFood = new Product("Сапун", new BigDecimal("3.00"),
                ProductCategory.NON_FOOD, 15);
        storeService.addProduct(nonFood);

        List<Product> foodProducts = storeService.getProductsByCategory(ProductCategory.FOOD);
        List<Product> nonFoodProducts = storeService.getProductsByCategory(ProductCategory.NON_FOOD);

        assertEquals(3, foodProducts.size()); // validProduct, expiredProduct, lowStockProduct
        assertEquals(1, nonFoodProducts.size()); // nonFood
    }

    @Test
    @DisplayName("Намиране на продукти с ниска наличност")
    void testLowStockProducts() {
        List<Product> lowStock = storeService.getLowStockProducts(10);

        assertTrue(lowStock.contains(lowStockProduct)); // има само 2
        assertFalse(lowStock.contains(validProduct)); // има 50
    }

    @Test
    @DisplayName("Финансови изчисления")
    void testFinancialCalculations() {
        BigDecimal totalSalary = storeService.getTotalSalaryCosts();
        assertEquals(new BigDecimal("2500.00"), totalSalary);

        assertTrue(storeService.getTotalDeliveryCosts().compareTo(BigDecimal.ZERO) > 0);
    }
}