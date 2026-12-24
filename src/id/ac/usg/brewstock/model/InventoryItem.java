package src.id.ac.usg.brewstock.model;

import java.io.Serializable;
import java.util.Objects;

public abstract class InventoryItem implements Stockable, Printable, Serializable, Comparable<InventoryItem> {
    private static final long serialVersionUID = 1L;

    private final Sku sku;
    private String name;
    private String unit;
    private double stock;
    private double minStock;
    private double unitPrice;

    public InventoryItem(String skuValue, String name, String unit,
                         double stock, double minStock, double unitPrice) {
        this.sku = new Sku(skuValue);
        setName(name);
        setUnit(unit);
        ensureNonNegative(stock, "Stok awal");
        this.stock = stock;
        setMinStock(minStock);
        setUnitPrice(unitPrice);
    }

    protected void ensureNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
    }

    protected void ensureNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " tidak boleh negatif");
        }
    }

    public Sku getSku() { return sku; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
    @Override
    public double getStock() { return stock; }
    public double getMinStock() { return minStock; }
    public double getUnitPrice() { return unitPrice; }

    public void setName(String name) {
        ensureNotBlank(name, "Nama barang");
        this.name = name.trim();
    }

    public void setUnit(String unit) {
        ensureNotBlank(unit, "Satuan");
        this.unit = unit.trim();
    }

    public void setMinStock(double minStock) {
        ensureNonNegative(minStock, "Stok minimum");
        this.minStock = minStock;
    }

    public void setUnitPrice(double unitPrice) {
        ensureNonNegative(unitPrice, "Harga satuan");
        this.unitPrice = unitPrice;
    }

    // Package-private: hanya kelas sepaket (DAO) yang merekonstruksi nilai stok langsung
    void setStock(double stock) {
        ensureNonNegative(stock, "Stok");
        this.stock = stock;
    }

    @Override
    public void addStock(double qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang masuk harus lebih dari 0");
        }
        this.stock += qty;
    }

    @Override
    public void deductStock(double qty) throws InsufficientStockException {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang keluar harus lebih dari 0");
        }
        if (qty > this.stock) {
            throw new InsufficientStockException(
                    "Stok " + name + " tidak cukup! Sisa: " + stock + " " + unit + ", diminta: " + qty + " " + unit
            );
        }
        this.stock -= qty;
    }

    public boolean isLowStock() {
        return stock <= minStock;
    }

    public double calculateStockValue() {
        return stock * unitPrice;
    }

    public abstract String getCategory();
    public abstract String getExtraDetail();
    public abstract double calculateReorderQty();

    @Override
    public String getSummary() {
        String status = isLowStock() ? "MENIPIS" : "AMAN";
        return name + " [" + sku.getValue() + " | " + stock + " " + unit + " | " + status + "]";
    }

    @Override
    public String toString() {
        return getSummary();
    }

    @Override
    public int compareTo(InventoryItem other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InventoryItem other)) return false;
        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }
}