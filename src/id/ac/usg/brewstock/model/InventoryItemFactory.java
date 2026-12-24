package src.id.ac.usg.brewstock.model;

public class InventoryItemFactory {
    public static InventoryItem createByCategory(String category, String sku, String name,
                                                 String unit, double stock, double minStock,
                                                 double unitPrice, String extraDetail) {
        String cat = category == null ? "" : category.trim().toUpperCase();
        return switch (cat) {
            case "BIJI_KOPI" -> new CoffeeBeanItem(sku, name, unit, stock, minStock, unitPrice, extraDetail);
            case "SUSU_SIRUP" -> new DairySyrupItem(sku, name, unit, stock, minStock, unitPrice,
                    parsePositiveInt(extraDetail, "Masa simpan (hari)"));
            case "KEMASAN" -> new PackagingItem(sku, name, unit, stock, minStock, unitPrice,
                    parsePositiveInt(extraDetail, "Isi per pack"));
            default -> throw new IllegalArgumentException("Kategori tidak dikenal: " + category);
        };
    }

    private static int parsePositiveInt(String raw, String fieldName) {
        try {
            int val = Integer.parseInt(raw == null ? "" : raw.trim());
            if (val < 1) throw new IllegalArgumentException(fieldName + " minimal 1");
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka bulat");
        }
    }
}