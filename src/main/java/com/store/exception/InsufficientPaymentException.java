package com.store.exception;

import java.math.BigDecimal;

public class InsufficientPaymentException extends Exception {
    private final BigDecimal requiredAmount;
    private final BigDecimal providedAmount;

    public InsufficientPaymentException(BigDecimal requiredAmount, BigDecimal providedAmount) {
        super(String.format("Недостатъчна сума за плащане. Нужни: %.2f лв, Дадени: %.2f лв",
                requiredAmount.doubleValue(), providedAmount.doubleValue()));
        this.requiredAmount = requiredAmount;
        this.providedAmount = providedAmount;
    }

    public BigDecimal getRequiredAmount() {
        return requiredAmount;
    }

    public BigDecimal getProvidedAmount() {
        return providedAmount;
    }
}