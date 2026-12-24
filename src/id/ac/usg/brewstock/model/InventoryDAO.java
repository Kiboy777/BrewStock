package src.id.ac.usg.brewstock.model;

import java.sql.SQLException;
import java.util.List;

public interface InventoryDAO {
    void insertItem(InventoryItem item) throws SQLException;
    InventoryItem findItemBySku(String sku) throws SQLException;
    List<InventoryItem> findAllItems() throws SQLException;
    void updateItem(InventoryItem item) throws SQLException;
    void deleteItem(String sku) throws SQLException;
    void applyStockMovement(InventoryItem item, StockTransaction tx) throws SQLException;
    List<StockTransaction> findTransactionsByType(TransactionType type) throws SQLException;
}