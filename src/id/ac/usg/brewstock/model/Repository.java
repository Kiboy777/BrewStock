package src.id.ac.usg.brewstock.model;

import java.util.ArrayList;
import java.util.List;

public class Repository<T> {
    private final List<T> data = new ArrayList<>();

    public void add(T item) { data.add(item); }
    public T getAt(int index) { return data.get(index); }
    public List<T> getAll() { return data; }
    public int count() { return data.size(); }

    public static <E extends InventoryItem> int countLowStock(List<E> items) {
        int count = 0;
        for (E item : items) {
            if (item.isLowStock()) count++;
        }
        return count;
    }

    public static <E extends InventoryItem> double sumStockValue(List<E> items) {
        double total = 0;
        for (E item : items) {
            total += item.calculateStockValue();
        }
        return total;
    }
}