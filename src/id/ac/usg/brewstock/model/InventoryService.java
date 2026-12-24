package src.id.ac.usg.brewstock.model;

import java.time.LocalDateTime;

public class InventoryService {
    private final InventoryDAO dao;
    private final StockValidator validator;

    public InventoryService(InventoryDAO dao, StockValidator validator) {
        this.dao = dao;
        this.validator = validator;
    }

    public StockTransaction recordMovement(String sku, TransactionType type, double qty,
                                           Staff staff, String note, LowStockAlert alert) throws Exception {
        try (InventorySession session = new InventorySession(staff.getName(), type)) {
            session.process();
            InventoryItem item = dao.findItemBySku(sku);
            validator.validateMovement(item, type, qty, staff);

            if (type == TransactionType.MASUK) {
                item.addStock(qty);
            } else {
                item.deductStock(qty);
            }

            StockTransaction tx = new StockTransaction(
                    0, item.getSku().getValue(), item.getName(), type, qty,
                    LocalDateTime.now(), staff.getName(), note
            );
            dao.applyStockMovement(item, tx);

            if (alert != null && item.isLowStock()) {
                alert.alert(item.getName(), item.getStock(), item.getMinStock());
            }
            return tx;
        }
    }
}