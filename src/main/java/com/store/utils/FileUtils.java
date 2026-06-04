package com.store.utils;

import com.store.model.Receipt;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {
    private static final String RECEIPTS_DIRECTORY = "receipts";

    static {
        try {
            Path receiptsPath = Paths.get(RECEIPTS_DIRECTORY);
            if (!Files.exists(receiptsPath)) {
                Files.createDirectories(receiptsPath);
            }
        } catch (IOException e) {
            System.err.println("Неуспешно създаване на директория за бележки: " + e.getMessage());
        }
    }

    public static void saveReceiptToFile(Receipt receipt) throws IOException {
        String fileName = String.format("%s/receipt_%d.txt", RECEIPTS_DIRECTORY, receipt.getSerialNumber());

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.print(receipt.getFormattedReceipt());
        }
    }

    public static void serializeReceipt(Receipt receipt) throws IOException {
        String fileName = String.format("%s/receipt_%d.ser", RECEIPTS_DIRECTORY, receipt.getSerialNumber());

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(receipt);
        }
    }

    public static Receipt deserializeReceipt(int receiptNumber) throws IOException, ClassNotFoundException {
        String fileName = String.format("%s/receipt_%d.ser", RECEIPTS_DIRECTORY, receiptNumber);

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return (Receipt) ois.readObject();
        }
    }
}
