package src.id.ac.usg.brewstock.model;

import java.io.Serializable;
import java.util.Objects;

public final class Sku implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String value;

    public Sku(String value) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (!normalized.matches("[A-Z0-9-]{3,15}")) {
            throw new IllegalArgumentException("Format SKU tidak valid (3-15 huruf/angka/strip): " + value);
        }
        this.value = normalized;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sku other)) return false;
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}