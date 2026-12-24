package src.id.ac.usg.brewstock.model;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class WarehouseFileUtil {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void saveItems(List<? extends InventoryItem> items, String path) throws IOException {
        Path target = Path.of(path);
        if (target.getParent() != null) Files.createDirectories(target.getParent());
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(target.toFile()))) {
            out.writeObject(new ArrayList<>(items));
        }
    }

    @SuppressWarnings("unchecked")
    public static List<InventoryItem> loadItems(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            return (List<InventoryItem>) in.readObject();
        }
    }

    public static void exportItemsCsv(List<? extends InventoryItem> items, String path) throws IOException {
        Path target = Path.of(path);
        if (target.getParent() != null) Files.createDirectories(target.getParent());
        try (BufferedWriter w = Files.newBufferedWriter(target)) {
            w.write("sku,nama,kategori,stok,min_stok,satuan,harga_unit,rekomendasi_restock,status");
            w.newLine();
            for (InventoryItem item : items) {
                String safeName = item.getName().replace(",", " ");
                String status = item.isLowStock() ? "MENIPIS" : "AMAN";
                w.write(item.getSku().getValue() + "," + safeName + "," + item.getCategory() + ","
                        + item.getStock() + "," + item.getMinStock() + "," + item.getUnit() + ","
                        + item.getUnitPrice() + "," + item.calculateReorderQty() + "," + status);
                w.newLine();
            }
        }
    }

    public static void exportTransactionsCsv(List<StockTransaction> txs, String path) throws IOException {
        Path target = Path.of(path);
        if (target.getParent() != null) Files.createDirectories(target.getParent());
        try (BufferedWriter w = Files.newBufferedWriter(target)) {
            w.write("tx_id,tanggal,jenis,sku,nama_barang,jumlah,petugas,catatan");
            w.newLine();
            for (StockTransaction tx : txs) {
                String safeName = tx.getItemName().replace(",", " ");
                String safeNote = tx.getNote().replace(",", " ");
                w.write(tx.getTxId() + "," + tx.getTxDate().format(FMT) + "," + tx.getType() + ","
                        + tx.getSku() + "," + safeName + "," + tx.getQuantity() + ","
                        + tx.getStaffName().replace(",", " ") + "," + safeNote);
                w.newLine();
            }
        }
    }
}