package com.store.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DateUtils {

    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    public static boolean isExpired(LocalDate expirationDate) {
        return LocalDate.now().isAfter(expirationDate);
    }

    public static boolean isNearExpiry(LocalDate expirationDate, int daysThreshold) {
        long daysUntilExpiry = daysBetween(LocalDate.now(), expirationDate);
        return daysUntilExpiry <= daysThreshold && daysUntilExpiry >= 0;
    }
}