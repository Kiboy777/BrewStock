package src.id.ac.usg.brewstock.model;

public class CoffeeBeanItem extends InventoryItem {
    private static final long serialVersionUID = 1L;
    private final String origin;

    public CoffeeBeanItem(String sku, String name, String unit, double stock,
                          double minStock, double unitPrice, String origin) {
        super(sku, name, unit, stock, minStock, unitPrice);
        ensureNotBlank(origin, "Asal/Origin kopi");
        this.origin = origin.trim();
    }

    public String getOrigin() { return origin; }

    @Override
    public String getCategory() { return "BIJI_KOPI"; }

    @Override
    public String getExtraDetail() { return origin; }

    // Biji kopi tahan lama & butuh buffer roasting -> target 2.5x stok minimum
    @Override
    public double calculateReorderQty() {
        return isLowStock() ? Math.max(0, (getMinStock() * 2.5) - getStock()) : 0;
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " - Origin: " + origin;
    }
}