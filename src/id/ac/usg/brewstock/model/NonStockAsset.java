package src.id.ac.usg.brewstock.model;

public class NonStockAsset implements Printable {
    private final String assetCode;
    private final String name;
    private final String condition;

    public NonStockAsset(String assetCode, String name, String condition) {
        this.assetCode = assetCode;
        this.name = name;
        this.condition = condition;
    }

    @Override
    public String getSummary() {
        return name + " [" + assetCode + ", Aset Tetap - Kondisi: " + condition + "]";
    }
}