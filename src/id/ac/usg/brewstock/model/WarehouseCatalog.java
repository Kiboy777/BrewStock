package src.id.ac.usg.brewstock.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WarehouseCatalog {
    private final String warehouseName;
    private final Map<String, InventoryItem> items = new HashMap<>();

    public WarehouseCatalog(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public void addItem(InventoryItem item) {
        items.put(item.getSku().getValue(), item);
    }

    public InventoryItem findBySku(String sku) {
        return items.get(sku.trim().toUpperCase());
    }

    // Overloading #1
    public InventoryItem search(int index) {
        List<InventoryItem> sorted = sortedByName();
        if (index < 0 || index >= sorted.size()) return null;
        return sorted.get(index);
    }

    // Overloading #2
    public InventoryItem search(String keyword) {
        for (InventoryItem item : items.values()) {
            if (item.getName().toLowerCase().contains(keyword.toLowerCase())) {
                return item;
            }
        }
        return null;
    }

    public List<InventoryItem> sortedByName() {
        List<InventoryItem> list = new ArrayList<>(items.values());
        list.sort(Comparator.comparing(InventoryItem::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public List<InventoryItem> getLowStockItems() {
        List<InventoryItem> result = new ArrayList<>();
        for (InventoryItem item : items.values()) {
            if (item.isLowStock()) result.add(item);
        }
        return result;
    }

    public List<DairySyrupItem> getDairyItemsByShelfLife() {
        List<DairySyrupItem> result = new ArrayList<>();
        for (InventoryItem item : items.values()) {
            if (item instanceof DairySyrupItem ds) {
                result.add(ds);
            }
        }
        result.sort(Comparator.comparingInt(DairySyrupItem::getShelfLifeDays));
        return result;
    }

    public String getWarehouseName() {
        return warehouseName;
    }
}