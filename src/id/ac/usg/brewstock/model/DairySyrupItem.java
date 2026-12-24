package src.id.ac.usg.brewstock.model;

public class DairySyrupItem extends InventoryItem {
    private static final long serialVersionUID = 1L;
    private final int shelfLifeDays;

    public DairySyrupItem(String sku, String name, String unit, double stock,
                          double minStock, double unitPrice, int shelfLifeDays) {
        super(sku, name, unit, stock, minStock, unitPrice);
        if (shelfLifeDays < 1) {
            throw new IllegalArgumentException("Masa simpan minimal 1 hari");
        }
        this.shelfLifeDays = shelfLifeDays;
    }

    public int getShelfLifeDays() { return shelfLifeDays; }

    @Override
    public String getCategory() { return "SUSU_SIRUP"; }

    @Override
    public String getExtraDetail() { return String.valueOf(shelfLifeDays); }

    // Susu/sirup mudah kedaluwarsa -> target restock hemat 1.5x stok minimum
    @Override
    public double calculateReorderQty() {
        return isLowStock() ? Math.max(0, (getMinStock() * 1.5) - getStock()) : 0;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " - Umur simpan: " + shelfLifeDays + " hari";
    }
}