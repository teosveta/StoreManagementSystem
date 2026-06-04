package com.store.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Date Utils Tests")
public class DateUtilsTest {

    @Test
    @DisplayName("Изчисляване на дни между дати")
    void testDaysBetween() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 5);

        assertEquals(4, DateUtils.daysBetween(start, end));
    }

    @Test
    @DisplayName("Проверка за изтекъл продукт")
    void testIsExpired() {
        LocalDate expiredDate = LocalDate.now().minusDays(1);
        LocalDate futureDate = LocalDate.now().plusDays(1);

        assertTrue(DateUtils.isExpired(expiredDate));
        assertFalse(DateUtils.isExpired(futureDate));
    }

    @Test
    @DisplayName("Проверка за близо изтичащ продукт")
    void testIsNearExpiry() {
        LocalDate nearExpiry = LocalDate.now().plusDays(2);
        LocalDate farFuture = LocalDate.now().plusDays(10);

        assertTrue(DateUtils.isNearExpiry(nearExpiry, 3));
        assertFalse(DateUtils.isNearExpiry(farFuture, 3));
    }
}
