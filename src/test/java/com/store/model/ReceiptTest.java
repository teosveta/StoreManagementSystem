package com.store.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Receipt Tests")
public class ReceiptTest {

    private Receipt receipt;
    private Cashier cashier;
    private List<ReceiptItem> items;

    // Създаване на касова бележка с тестови данни
    @BeforeEach
    void setUp() {
        cashier = new Cashier(1, "Мария Георгиева", new BigDecimal("2400.00"));

        items = new ArrayList<>();
        items.add(new ReceiptItem(1, "Мляко", 2, new BigDecimal("3.00")));
        items.add(new ReceiptItem(2, "Хляб", 1, new BigDecimal("2.50")));

        receipt = new Receipt(123, cashier, items);
    }

    @Test
    @DisplayName("Създаване на касова бележка")
    void testReceiptCreation() {
        assertEquals(123, receipt.getSerialNumber());
        assertEquals(cashier, receipt.getCashier());
        assertEquals(2, receipt.getItems().size());
        assertNotNull(receipt.getIssueDateTime());
    }

    @Test
    @DisplayName("Изчисляване на обща сума")
    void testTotalAmount() {
        // 2 * 3.00 + 1 * 2.50 = 8.50
        assertEquals(new BigDecimal("8.50"), receipt.getTotalAmount());
    }

    @Test
    @DisplayName("Форматиране на касова бележка")
    void testFormattedReceipt() {
        String formatted = receipt.getFormattedReceipt();

        assertTrue(formatted.contains("КАСОВА БЕЛЕЖКА"));
        assertTrue(formatted.contains("123"));
        assertTrue(formatted.contains("Мария Георгиева"));
        assertTrue(formatted.contains("Мляко"));
        assertTrue(formatted.contains("8.50"));
    }

    @Test
    @DisplayName("Равенство на касови бележки")
    void testReceiptEquality() {
        Receipt receipt1 = new Receipt(100, cashier, items);
        Receipt receipt2 = new Receipt(100, cashier, new ArrayList<>());
        Receipt receipt3 = new Receipt(200, cashier, items);

        assertEquals(receipt1, receipt2); // същ сериен номер
        assertNotEquals(receipt1, receipt3); // различен сериен номер
    }
}