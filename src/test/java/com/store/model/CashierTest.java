package com.store.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cashier Tests")
public class CashierTest {

    @Test
    @DisplayName("Създаване на касиер")
    void testCashierCreation() {
        Cashier cashier = new Cashier(1, "Петър Петров", new BigDecimal("2600.00"));

        assertEquals(1, cashier.getId());
        assertEquals("Петър Петров", cashier.getName());
        assertEquals(new BigDecimal("2600.00"), cashier.getMonthlySalary());
    }

    @Test
    @DisplayName("Равенство на касиери по ID")
    void testCashierEquality() {
        Cashier cashier1 = new Cashier(1, "Иван", new BigDecimal("2500.00"));
        Cashier cashier2 = new Cashier(1, "Георги", new BigDecimal("3000.00"));
        Cashier cashier3 = new Cashier(2, "Иван", new BigDecimal("2500.00"));

        assertEquals(cashier1, cashier2); // същото ID
        assertNotEquals(cashier1, cashier3); // различно ID
        assertEquals(cashier1.hashCode(), cashier2.hashCode());
    }

    @Test
    @DisplayName("toString метод")
    void testToString() {
        Cashier cashier = new Cashier(5, "Анна Димитрова", new BigDecimal("2800.00"));
        String result = cashier.toString();

        assertTrue(result.contains("5"));
        assertTrue(result.contains("Анна Димитрова"));
        assertTrue(result.contains("2800"));
    }
}