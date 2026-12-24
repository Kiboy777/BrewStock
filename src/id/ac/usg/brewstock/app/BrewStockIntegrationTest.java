package src.id.ac.usg.brewstock.app;

import java.util.List;
import src.id.ac.usg.brewstock.controller.InventoryController;
import src.id.ac.usg.brewstock.controller.TransactionController;
import src.id.ac.usg.brewstock.model.CoffeeBeanItem;
import src.id.ac.usg.brewstock.model.DairySyrupItem;
import src.id.ac.usg.brewstock.model.DatabaseConnection;
import src.id.ac.usg.brewstock.model.InsufficientStockException;
import src.id.ac.usg.brewstock.model.InventoryItem;
import src.id.ac.usg.brewstock.model.InventoryItemFactory;
import src.id.ac.usg.brewstock.model.NonStockAsset;
import src.id.ac.usg.brewstock.model.PackagingItem;
import src.id.ac.usg.brewstock.model.Printable;
import src.id.ac.usg.brewstock.model.WarehouseCatalog;
import src.id.ac.usg.brewstock.model.WarehouseFileUtil;

public class BrewStockIntegrationTest {
    public static void main(String[] args) throws Exception {
        System.out.println("Singleton DB sama? "
                + (DatabaseConnection.getInstance() == DatabaseConnection.getInstance()));

        // Polimorfisme perhitungan jumlah restock & LSP NonStockAsset
        InventoryItem bean = InventoryItemFactory.createByCategory("BIJI_KOPI", "UJI-1", "Toraja", "gram", 500, 1000, 200, "Toraja");
        InventoryItem milk = InventoryItemFactory.createByCategory("SUSU_SIRUP", "UJI-2", "Oat Milk", "ml", 800, 1000, 40, "10");
        InventoryItem cup = InventoryItemFactory.createByCategory("KEMASAN", "UJI-3", "Cup 12oz", "pcs", 80, 100, 700, "50");

        System.out.println("Format SKU static: " + Printable.formatSku(bean.getSku().getValue()));
        System.out.println("Reorder Kopi (2.5x min): " + bean.calculateReorderQty());
        System.out.println("Reorder Susu (1.5x min): " + milk.calculateReorderQty());
        System.out.println("Reorder Cup (kelipatan 50): " + cup.calculateReorderQty());
        System.out.println(new NonStockAsset("AST-01", "Mesin Espresso 2 Group", "Baik").getSummary());

        // WarehouseCatalog HashMap + Overloading + instanceof pattern
        WarehouseCatalog catalog = new WarehouseCatalog("Gudang Uji");
        catalog.addItem(bean); catalog.addItem(milk); catalog.addItem(cup);
        System.out.println("Search overload String 'Oat': " + catalog.search("Oat").getSku().getValue());
        System.out.println("Jumlah Dairy terdeteksi: " + catalog.getDairyItemsByShelfLife().size());

        // Uji penuh Controller -> Service -> DAO -> ACID Transaction -> Exception -> File I/O
        InventoryController ic = new InventoryController();
        TransactionController tc = new TransactionController();
        int awal = ic.semuaBarang().size();

        ic.tambahBarang("BIJI_KOPI", "TST-01", "Kopi Uji Flores", "gram", 1000, 800, 180, "Flores Bajawa");
        System.out.println("Setelah tambah TST-01: " + ic.semuaBarang().size() + " (awal: " + awal + ")");

        tc.prosesBarangMasuk("TST-01", 500, "STF01", "Diky", "Owner", "Supplier test", null);
        tc.prosesBarangKeluar("TST-01", 900, "STF02", "Kiboy", "Head Barista", "Restock bar",
                (nama, sisa, min) -> System.out.println("ALERT -> " + nama + " sisa " + sisa + " (min " + min + ")"));

        try {
            tc.prosesBarangKeluar("TST-01", 9999, "STF02", "Kiboy", "Head Barista", "Melebihi stok", null);
        } catch (InsufficientStockException ex) {
            System.out.println("Ditolak benar: " + ex.getMessage());
        }

        ic.backupDat("data/stok_gudang.dat");
        ic.eksporStokCsv("data/stok_gudang.csv");
        tc.eksporRiwayatCsv("data/riwayat_transaksi.csv");
        List<InventoryItem> loaded = WarehouseFileUtil.loadItems("data/stok_gudang.dat");
        System.out.println("Dimuat dari .dat: " + loaded.size() + " item");

        ic.hapusBarang("TST-01");
        System.out.println("Setelah dibersihkan: " + ic.semuaBarang().size());
    }
}