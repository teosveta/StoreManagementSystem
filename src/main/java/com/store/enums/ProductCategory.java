package com.store.enums;

public enum ProductCategory {
    FOOD("Храна"),
    NON_FOOD("Нехранителни стоки");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}