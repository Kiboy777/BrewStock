package src.id.ac.usg.brewstock.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class StockTransaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int txId;
    private final String sku;
    private final String itemName;
    private final TransactionType type;
    private final double quantity;
    private final LocalDateTime txDate;
    private final String staffName;
    private final String note;

    public StockTransaction(int txId, String sku, String itemName, TransactionType type,
                            double quantity, LocalDateTime txDate, String staffName, String note) {
        this.txId = txId;
        this.sku = sku;
        this.itemName = itemName;
        this.type = type;
        this.quantity = quantity;
        this.txDate = txDate;
        this.staffName = staffName;
        this.note = (note == null || note.isBlank()) ? "-" : note.trim();
    }

    public StockTransaction(String sku, String itemName, TransactionType type,
                            double quantity, String staffName, String note) {
        this(0, sku, itemName, type, quantity, LocalDateTime.now(), staffName, note);
    }

    public int getTxId() { return txId; }
    void setTxId(int txId) { this.txId = txId; }
    public String getSku() { return sku; }
    public String getItemName() { return itemName; }
    public TransactionType getType() { return type; }
    public double getQuantity() { return quantity; }
    public LocalDateTime getTxDate() { return txDate; }
    public String getStaffName() { return staffName; }
    public String getNote() { return note; }

    public String getSummary() {
        return "[" + type + "] " + itemName + " (" + sku + ") sejumlah " + quantity + " oleh " + staffName;
    }
}