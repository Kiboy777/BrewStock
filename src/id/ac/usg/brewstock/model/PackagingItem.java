package src.id.ac.usg.brewstock.model;

public class PackagingItem extends InventoryItem {
    private static final long serialVersionUID = 1L;
    private final int packSize;

    public PackagingItem(String sku, String name, String unit, double stock,
                         double minStock, double unitPrice, int packSize) {
        super(sku, name, unit, stock, minStock, unitPrice);
        if (packSize < 1) {
            throw new IllegalArgumentException("Isi per pack minimal 1");
        }
        this.packSize = packSize;
    }

    public int getPackSize() { return packSize; }

    @Override
    public String getCategory() { return "KEMASAN"; }

    @Override
    public String getExtraDetail() { return String.valueOf(packSize); }

    // Kemasan dibeli grosir -> dibulatkan ke atas kelipatan packSize
    @Override
    public double calculateReorderQty() {
        if (!isLowStock()) return 0;
        double needed = Math.max(0, (getMinStock() * 2.0) - getStock());
        return Math.ceil(needed / packSize) * packSize;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " - Grosir: " + packSize + " " + getUnit() + "/pack";
    }
}