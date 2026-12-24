package src.id.ac.usg.brewstock.model;

public interface Stockable {
    double getStock();
    void addStock(double qty);
    void deductStock(double qty) throws InsufficientStockException;
}