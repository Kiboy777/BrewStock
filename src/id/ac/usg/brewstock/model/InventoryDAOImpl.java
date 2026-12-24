package src.id.ac.usg.brewstock.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAOImpl implements InventoryDAO {
    private static final String SQL_INSERT_ITEM =
            "INSERT INTO inventory_items (sku, name, category, unit, stock, min_stock, unit_price, extra_detail) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_FIND_ITEM =
            "SELECT * FROM inventory_items WHERE sku = ?";
    private static final String SQL_FIND_ALL_ITEMS =
            "SELECT * FROM inventory_items ORDER BY name";
    private static final String SQL_UPDATE_ITEM =
            "UPDATE inventory_items SET name=?, category=?, unit=?, stock=?, min_stock=?, unit_price=?, extra_detail=? WHERE sku=?";
    private static final String SQL_DELETE_ITEM =
            "DELETE FROM inventory_items WHERE sku = ?";
    private static final String SQL_UPDATE_STOCK =
            "UPDATE inventory_items SET stock = ? WHERE sku = ?";
    private static final String SQL_INSERT_TX =
            "INSERT INTO stock_transactions (sku, item_name, tx_type, quantity, tx_date, staff_name, note) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_FIND_TX_ALL =
            "SELECT * FROM stock_transactions ORDER BY tx_date DESC, tx_id DESC";
    private static final String SQL_FIND_TX_BY_TYPE =
            "SELECT * FROM stock_transactions WHERE tx_type = ? ORDER BY tx_date DESC, tx_id DESC";

    @Override
    public void insertItem(InventoryItem item) throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT_ITEM)) {
            ps.setString(1, item.getSku().getValue());
            ps.setString(2, item.getName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getUnit());
            ps.setDouble(5, item.getStock());
            ps.setDouble(6, item.getMinStock());
            ps.setDouble(7, item.getUnitPrice());
            ps.setString(8, item.getExtraDetail());
            ps.executeUpdate();
        }
    }

    @Override
    public InventoryItem findItemBySku(String sku) throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ITEM)) {
            ps.setString(1, sku.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toItem(rs) : null;
            }
        }
    }

    @Override
    public List<InventoryItem> findAllItems() throws SQLException {
        List<InventoryItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL_ITEMS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toItem(rs));
            }
        }
        return list;
    }

    @Override
    public void updateItem(InventoryItem item) throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_ITEM)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getUnit());
            ps.setDouble(4, item.getStock());
            ps.setDouble(5, item.getMinStock());
            ps.setDouble(6, item.getUnitPrice());
            ps.setString(7, item.getExtraDetail());
            ps.setString(8, item.getSku().getValue());
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteItem(String sku) throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_ITEM)) {
            ps.setString(1, sku.trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    // Transaksi ACID: update stok & simpan riwayat harus sama-sama sukses atau sama-sama batal
    @Override
    public void applyStockMovement(InventoryItem item, StockTransaction tx) throws SQLException {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = conn.prepareStatement(SQL_UPDATE_STOCK);
                 PreparedStatement psInsert = conn.prepareStatement(SQL_INSERT_TX, Statement.RETURN_GENERATED_KEYS)) {

                psUpdate.setDouble(1, item.getStock());
                psUpdate.setString(2, item.getSku().getValue());
                psUpdate.executeUpdate();

                psInsert.setString(1, tx.getSku());
                psInsert.setString(2, tx.getItemName());
                psInsert.setString(3, tx.getType().name());
                psInsert.setDouble(4, tx.getQuantity());
                psInsert.setTimestamp(5, Timestamp.valueOf(tx.getTxDate()));
                psInsert.setString(6, tx.getStaffName());
                psInsert.setString(7, tx.getNote());
                psInsert.executeUpdate();

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        tx.setTxId(keys.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public List<StockTransaction> findTransactionsByType(TransactionType type) throws SQLException {
        List<StockTransaction> list = new ArrayList<>();
        String sql = (type == null) ? SQL_FIND_TX_ALL : SQL_FIND_TX_BY_TYPE;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (type != null) {
                ps.setString(1, type.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new StockTransaction(
                            rs.getInt("tx_id"),
                            rs.getString("sku"),
                            rs.getString("item_name"),
                            TransactionType.valueOf(rs.getString("tx_type")),
                            rs.getDouble("quantity"),
                            rs.getTimestamp("tx_date").toLocalDateTime(),
                            rs.getString("staff_name"),
                            rs.getString("note")
                    ));
                }
            }
        }
        return list;
    }

    private InventoryItem toItem(ResultSet rs) throws SQLException {
        double stock = rs.getDouble("stock");
        InventoryItem item = InventoryItemFactory.createByCategory(
                rs.getString("category"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getString("unit"),
                stock,
                rs.getDouble("min_stock"),
                rs.getDouble("unit_price"),
                rs.getString("extra_detail")
        );
        item.setStock(stock); // Akses package-private
        return item;
    }
}