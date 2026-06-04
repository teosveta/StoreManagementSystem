package com.store.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

public class Cashier implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final String name;
    private final BigDecimal monthlySalary;

    public Cashier(int id, String name, BigDecimal monthlySalary) {
        this.id = id;
        this.name = name;
        this.monthlySalary = monthlySalary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cashier cashier = (Cashier) o;
        return id == cashier.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Cashier{id=%d, name='%s', salary=%.2f}",
                id, name, monthlySalary.doubleValue());
    }
}