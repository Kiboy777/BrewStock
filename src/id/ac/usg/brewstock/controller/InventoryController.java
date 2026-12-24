package src.id.ac.usg.brewstock.controller;

import java.util.List;
import src.id.ac.usg.brewstock.model.InventoryDAO;
import src.id.ac.usg.brewstock.model.InventoryDAOImpl;
import src.id.ac.usg.brewstock.model.InventoryItem;
import src.id.ac.usg.brewstock.model.InventoryItemFactory;
import src.id.ac.usg.brewstock.model.InventoryService;
import src.id.ac.usg.brewstock.model.Repository;
import src.id.ac.usg.brewstock.model.StockValidator;
import src.id.ac.usg.brewstock.model.WarehouseFileUtil;

public class InventoryController {
    private final InventoryDAO dao;
    private final InventoryService service;

    public InventoryController() {
        this.dao = new InventoryDAOImpl();
        this.service = new InventoryService(this.dao, new StockValidator());
    }

    public InventoryController(InventoryDAO dao, InventoryService service) {
        this.dao = dao;
        this.service = service;
    }

    public List<InventoryItem> semuaBarang() throws Exception {
        return dao.findAllItems();
    }

    public void tambahBarang(String category, String sku, String name, String unit,
                             double stock, double minStock, double unitPrice,
                             String extraDetail) throws Exception {
        InventoryItem item = InventoryItemFactory.createByCategory(
                category, sku, name, unit, stock, minStock, unitPrice, extraDetail
        );
        dao.insertItem(item);
    }

    public void ubahBarang(String category, String sku, String name, String unit,
                           double stock, double minStock, double unitPrice,
                           String extraDetail) throws Exception {
        if (dao.findItemBySku(sku) == null) {
            throw new IllegalArgumentException("SKU tidak ditemukan: " + sku);
        }
        InventoryItem updated = InventoryItemFactory.createByCategory(
                category, sku, name, unit, stock, minStock, unitPrice, extraDetail
        );
        dao.updateItem(updated);
    }

    public void hapusBarang(String sku) throws Exception {
        dao.deleteItem(sku);
    }

    public int hitungStokMenipis() throws Exception {
        return Repository.countLowStock(dao.findAllItems());
    }

    public double hitungTotalNilaiStok() throws Exception {
        return Repository.sumStockValue(dao.findAllItems());
    }

    public void eksporStokCsv(String path) throws Exception {
        WarehouseFileUtil.exportItemsCsv(dao.findAllItems(), path);
    }

    public void backupDat(String path) throws Exception {
        WarehouseFileUtil.saveItems(dao.findAllItems(), path);
    }

    public InventoryService getService() {
        return service;
    }
}