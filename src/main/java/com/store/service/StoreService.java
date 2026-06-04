package com.store.service;

import com.store.enums.ProductCategory;
import com.store.exception.ExpiredProductException;
import com.store.exception.InsufficientPaymentException;
import com.store.exception.InsufficientStockException;
import com.store.model.*;
import com.store.utils.DateUtils;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class StoreService {
    private final Map<Integer, Product> products;
    private final Map<Integer, Cashier> cashiers;
    private final PricingService pricingService;
    private final ReceiptService receiptService;
    private BigDecimal totalDeliveryCosts;

    public StoreService(BigDecimal foodMarkup, BigDecimal nonFoodMarkup,
                        int nearExpiryDays, BigDecimal nearExpiryDiscount) {
        this.products = new HashMap<>();
        this.cashiers = new HashMap<>();
        this.pricingService = new PricingService(foodMarkup, nonFoodMarkup, nearExpiryDays, nearExpiryDiscount);
        this.receiptService = new ReceiptService();
        this.totalDeliveryCosts = BigDecimal.ZERO;
    }

    // === PRODUCT MANAGEMENT ===
    public int addProduct(Product product) {
        products.put(product.getId(), product);
        BigDecimal productCost = product.getDeliveryPrice()
                .multiply(BigDecimal.valueOf(product.getStockQuantity()));
        totalDeliveryCosts = totalDeliveryCosts.add(productCost);
        return product.getId();
    }

    public Product getProduct(int productId) {
        return products.get(productId);
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    // Stream API: Филтриране на продукти по категория
    public List<Product> getProductsByCategory(ProductCategory category) {
        return products.values().stream()
                .filter(product -> product.getCategory() == category)
                .collect(Collectors.toList());
    }

    // Stream API: Намиране на продукти близо до изтичане
    public List<Product> getNearExpiryProducts(int daysThreshold) {
        return products.values().stream()
                .filter(product -> product.getExpirationDate().isPresent())
                .filter(product -> DateUtils.isNearExpiry(product.getExpirationDate().get(), daysThreshold))
                .collect(Collectors.toList());
    }

    // Stream API: Намиране на продукти с ниска наличност
    public List<Product> getLowStockProducts(int threshold) {
        return products.values().stream()
                .filter(product -> product.getStockQuantity() <= threshold)
                .sorted(Comparator.comparingInt(Product::getStockQuantity))
                .collect(Collectors.toList());
    }

    // === CASHIER MANAGEMENT ===
    public void addCashier(Cashier cashier) {
        cashiers.put(cashier.getId(), cashier);
    }

    public Cashier getCashier(int cashierId) {
        return cashiers.get(cashierId);
    }

    public List<Cashier> getAllCashiers() {
        return new ArrayList<>(cashiers.values());
    }

    // === SALES OPERATIONS ===
    public Receipt processSale(int cashierId, Map<Integer, Integer> productQuantities, BigDecimal customerPayment)
            throws InsufficientStockException, ExpiredProductException, InsufficientPaymentException, IOException {

        Cashier cashier = getCashier(cashierId);
        if (cashier == null) {
            throw new IllegalArgumentException("Касиер с ID " + cashierId + " не е намерен");
        }

        List<ReceiptItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Валидация на всички продукти
        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = getProduct(productId);
            if (product == null) {
                throw new IllegalArgumentException("Продукт с ID " + productId + " не е намерен");
            }

            // Проверяване за просрочен продукт (само ако има дата на годност)
            if (product.getExpirationDate().isPresent() &&
                    DateUtils.isExpired(product.getExpirationDate().get())) {
                throw new ExpiredProductException(product.getName());
            }

            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException(product.getName(), quantity, product.getStockQuantity());
            }
        }

        // Обработка на продуктите
        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = getProduct(productId);
            BigDecimal unitPrice = pricingService.calculateSellingPrice(product);

            ReceiptItem item = new ReceiptItem(productId, product.getName(), quantity, unitPrice);
            items.add(item);
            totalAmount = totalAmount.add(item.getTotalPrice());

            product.reduceStock(quantity);
        }

        if (customerPayment.compareTo(totalAmount) < 0) {
            throw new InsufficientPaymentException(totalAmount, customerPayment);
        }

        Receipt receipt = new Receipt(receiptService.getNextReceiptNumber(), cashier, items);
        receiptService.processReceipt(receipt);

        return receipt;
    }

    // === FINANCIAL CALCULATIONS (Stream API) ===
    public BigDecimal getTotalSalaryCosts() {
        return cashiers.values().stream()
                .map(Cashier::getMonthlySalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalDeliveryCosts() {
        return totalDeliveryCosts;
    }

    public BigDecimal getTotalRevenue() {
        return receiptService.getTotalTurnover();
    }

    public BigDecimal calculateProfit() {
        return getTotalRevenue()
                .subtract(getTotalSalaryCosts())
                .subtract(getTotalDeliveryCosts());
    }

    public void printFinancialReport() {
        System.out.println("\n=== ФИНАНСОВ ОТЧЕТ ===");
        System.out.printf("Общи приходи: %.2f лв%n", getTotalRevenue().doubleValue());
        System.out.printf("Разходи за заплати: %.2f лв%n", getTotalSalaryCosts().doubleValue());
        System.out.printf("Разходи за доставка: %.2f лв%n", getTotalDeliveryCosts().doubleValue());
        System.out.printf("Обща печалба: %.2f лв%n", calculateProfit().doubleValue());
        System.out.printf("Общо издадени бележки: %d%n", receiptService.getTotalReceiptsIssued());
        System.out.println("========================");
    }

    public ReceiptService getReceiptService() {
        return receiptService;
    }
}
