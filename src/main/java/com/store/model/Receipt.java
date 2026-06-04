package com.store.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int serialNumber;
    private final Cashier cashier;
    private final LocalDateTime issueDateTime;
    private final List<ReceiptItem> items;
    private final BigDecimal totalAmount;

    public Receipt(int serialNumber, Cashier cashier, List<ReceiptItem> items) {
        this.serialNumber = serialNumber;
        this.cashier = cashier;
        this.issueDateTime = LocalDateTime.now();
        this.items = new ArrayList<>(items);
        this.totalAmount = items.stream()
                .map(ReceiptItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public Cashier getCashier() {
        return cashier;
    }

    public LocalDateTime getIssueDateTime() {
        return issueDateTime;
    }

    public List<ReceiptItem> getItems() {
        return new ArrayList<>(items);
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getFormattedReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== КАСОВА БЕЛЕЖКА ===\n");
        sb.append("Номер: ").append(serialNumber).append("\n");
        sb.append("Касиер: ").append(cashier.getName()).append("\n");
        sb.append("Дата/Час: ").append(issueDateTime.format(FORMATTER)).append("\n");
        sb.append("=========================\n");

        items.forEach(item -> sb.append(item.toString()).append("\n"));

        sb.append("=========================\n");
        sb.append("ОБЩО: ").append(String.format("%.2f лв", totalAmount.doubleValue())).append("\n");
        sb.append("=========================\n");

        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Receipt receipt = (Receipt) o;
        return serialNumber == receipt.serialNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serialNumber);
    }
}