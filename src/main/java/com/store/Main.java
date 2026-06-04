package com.store;

import com.store.enums.ProductCategory;
import com.store.exception.ExpiredProductException;
import com.store.exception.InsufficientPaymentException;
import com.store.exception.InsufficientStockException;
import com.store.model.Cashier;
import com.store.model.Product;
import com.store.service.StoreService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        StoreService store = new StoreService(
                new BigDecimal("25.0"), new BigDecimal("40.0"),
                3, new BigDecimal("20.0")
        );

        try {
            // Добавяне на касиери
            store.addCashier(new Cashier(1, "Алиса Петрова", new BigDecimal("2500.00")));
            store.addCashier(new Cashier(2, "Борис Иванов", new BigDecimal("2300.00")));

            // Добавяне на продукти
            int mlqkoID = store.addProduct(new Product("Мляко", new BigDecimal("2.50"),
                    ProductCategory.FOOD, LocalDate.now().plusDays(5), 50));

            int hlqbID = store.addProduct(new Product("Хляб", new BigDecimal("1.80"),
                    ProductCategory.FOOD, LocalDate.now().plusDays(2), 30));

            int shampoanID = store.addProduct(new Product("Шампоан", new BigDecimal("8.00"),
                    ProductCategory.NON_FOOD, 20));

            int kiseloMlqkoID = store.addProduct(new Product("Кисело мляко", new BigDecimal("1.20"),
                    ProductCategory.FOOD, LocalDate.now().minusDays(1), 10));

            System.out.println("=== ДЕМОНСТРАЦИЯ НА МАГАЗИНСКАТА СИСТЕМА ===\n");

            // Демонстрация на Stream API
            System.out.println("=== Stream API Демонстрация ===");
            System.out.println("Продукти близо до изтичане:");
            store.getNearExpiryProducts(3).forEach(System.out::println);

            System.out.println("\nПродукти с ниска наличност (под 35):");
            store.getLowStockProducts(35).forEach(System.out::println);

            System.out.println("\nХранителни продукти:");
            store.getProductsByCategory(ProductCategory.FOOD).forEach(System.out::println);

            // Демонстрация на успешна продажба
            System.out.println("\n1. Обработка на успешна продажба...");
            Map<Integer, Integer> order1 = new HashMap<>();
            order1.put(mlqkoID, 2);
            order1.put(shampoanID, 1);

            store.processSale(1, order1, new BigDecimal("50.00"));

            // Демонстрация на отстъпка за близо изтичащи
            System.out.println("\n2. Продажба с отстъпка за близо изтичащи продукти...");
            Map<Integer, Integer> order2 = new HashMap<>();
            order2.put(hlqbID, 3);

            store.processSale(2, order2, new BigDecimal("20.00"));

            // Демонстрация на изключения
            System.out.println("\n3. Демонстрация на обработка на грешки...");

            try {
                Map<Integer, Integer> order3 = new HashMap<>();
                order3.put(kiseloMlqkoID, 1);
                store.processSale(1, order3, new BigDecimal("10.00"));
            } catch (ExpiredProductException e) {
                System.out.println("Очаквана грешка: " + e.getMessage());
            }

            try {
                Map<Integer, Integer> order4 = new HashMap<>();
                order4.put(mlqkoID, 100);
                store.processSale(1, order4, new BigDecimal("500.00"));
            } catch (InsufficientStockException e) {
                System.out.println("Очаквана грешка: " + e.getMessage());
            }

            try {
                Map<Integer, Integer> order5 = new HashMap<>();
                order5.put(shampoanID, 2);
                store.processSale(1, order5, new BigDecimal("10.00"));
            } catch (InsufficientPaymentException e) {
                System.out.println("Очаквана грешка: " + e.getMessage());
            }

            store.printFinancialReport();

        } catch (Exception e) {
            System.err.println("Възникна грешка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}