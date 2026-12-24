package src.id.ac.usg.brewstock.model;

public class InventorySession implements AutoCloseable {
    private final String staffName;
    private final TransactionType type;

    public InventorySession(String staffName, TransactionType type) {
        this.staffName = staffName;
        this.type = type;
        System.out.println("Sesi gudang dibuka: " + staffName + " (" + type + ")");
    }

    public void process() {
        System.out.println("Memvalidasi dan mencatat mutasi stok...");
    }

    @Override
    public void close() {
        System.out.println("Sesi gudang ditutup: " + staffName);
    }
}