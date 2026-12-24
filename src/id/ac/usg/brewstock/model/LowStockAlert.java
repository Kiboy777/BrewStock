package src.id.ac.usg.brewstock.model;

@FunctionalInterface
public interface LowStockAlert {
    void alert(String itemName, double currentStock, double minStock);
}