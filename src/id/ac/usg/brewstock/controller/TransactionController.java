package src.id.ac.usg.brewstock.controller;

import java.util.List;
import src.id.ac.usg.brewstock.model.InventoryDAO;
import src.id.ac.usg.brewstock.model.InventoryDAOImpl;
import src.id.ac.usg.brewstock.model.InventoryItem;
import src.id.ac.usg.brewstock.model.InventoryService;
import src.id.ac.usg.brewstock.model.LowStockAlert;
import src.id.ac.usg.brewstock.model.Staff;
import src.id.ac.usg.brewstock.model.StockTransaction;
import src.id.ac.usg.brewstock.model.StockValidator;
import src.id.ac.usg.brewstock.model.TransactionType;
import src.id.ac.usg.brewstock.model.WarehouseFileUtil;

public class TransactionController {
    private final InventoryDAO dao;
    private final InventoryService service;

    public TransactionController() {
        this.dao = new InventoryDAOImpl();
        this.service = new InventoryService(this.dao, new StockValidator());
    }

    public List<InventoryItem> semuaBarang() throws Exception {
        return dao.findAllItems();
    }

    public StockTransaction prosesBarangMasuk(String sku, double qty, String staffId,
                                                String staffName, String role, String note,
                                                LowStockAlert alert) throws Exception {
        Staff staff = new Staff(staffId, staffName, role);
        return service.recordMovement(sku, TransactionType.MASUK, qty, staff, note, alert);
    }

    public StockTransaction prosesBarangKeluar(String sku, double qty, String staffId,
                                                 String staffName, String role, String note,
                                                 LowStockAlert alert) throws Exception {
        Staff staff = new Staff(staffId, staffName, role);
        return service.recordMovement(sku, TransactionType.KELUAR, qty, staff, note, alert);
    }

    public List<StockTransaction> riwayatTransaksi(TransactionType filter) throws Exception {
        return dao.findTransactionsByType(filter);
    }

    public void eksporRiwayatCsv(String path) throws Exception {
        WarehouseFileUtil.exportTransactionsCsv(dao.findTransactionsByType(null), path);
    }
}