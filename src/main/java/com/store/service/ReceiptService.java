package com.store.service;

import com.store.model.Receipt;
import com.store.utils.FileUtils;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class ReceiptService {
    private final AtomicInteger receiptCounter;
    private BigDecimal totalTurnover;
    private final Set<Receipt> allReceipts;

    public ReceiptService() {
        this.receiptCounter = new AtomicInteger(0);
        this.totalTurnover = BigDecimal.ZERO;
        this.allReceipts = new HashSet<>();
    }

    public int getNextReceiptNumber() {
        return receiptCounter.incrementAndGet();
    }

    public void processReceipt(Receipt receipt) throws IOException {
        allReceipts.add(receipt);
        totalTurnover = totalTurnover.add(receipt.getTotalAmount());

        System.out.println(receipt.getFormattedReceipt());
        FileUtils.saveReceiptToFile(receipt);
        FileUtils.serializeReceipt(receipt);
    }

    public int getTotalReceiptsIssued() {
        return receiptCounter.get();
    }

    public BigDecimal getTotalTurnover() {
        return totalTurnover;
    }

    public Set<Receipt> getAllReceipts() {
        return new HashSet<>(allReceipts);
    }
}