package src.id.ac.usg.brewstock.model;

public interface Printable {
    String getSummary();

    default void printLabel() {
        System.out.println("=== LABEL GUDANG ===");
        System.out.println(getSummary());
        System.out.println("====================");
    }

    static String formatSku(String sku) {
        return "[" + sku.trim().toUpperCase() + "]";
    }
}