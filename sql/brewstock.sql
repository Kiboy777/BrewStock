CREATE DATABASE IF NOT EXISTS brewstock_db;
USE brewstock_db;

CREATE TABLE IF NOT EXISTS inventory_items (
    sku VARCHAR(15) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category ENUM('BIJI_KOPI', 'SUSU_SIRUP', 'KEMASAN') NOT NULL,
    unit VARCHAR(20) NOT NULL,
    stock DOUBLE NOT NULL DEFAULT 0,
    min_stock DOUBLE NOT NULL DEFAULT 0,
    unit_price DOUBLE NOT NULL DEFAULT 0,
    extra_detail VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS stock_transactions (
    tx_id INT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(15) NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    tx_type ENUM('MASUK', 'KELUAR') NOT NULL,
    quantity DOUBLE NOT NULL,
    tx_date DATETIME NOT NULL,
    staff_name VARCHAR(100) NOT NULL,
    note VARCHAR(255) NOT NULL,
    FOREIGN KEY (sku) REFERENCES inventory_items(sku) ON DELETE CASCADE
);

INSERT IGNORE INTO inventory_items (sku, name, category, unit, stock, min_stock, unit_price, extra_detail) VALUES
('KP-001', 'Biji Kopi Arabika Gayo', 'BIJI_KOPI', 'gram', 4500, 1500, 220, 'Aceh Gayo'),
('KP-002', 'Biji Kopi Robusta Temanggung', 'BIJI_KOPI', 'gram', 3000, 1000, 110, 'Temanggung'),
('SS-001', 'Susu UHT Full Cream', 'SUSU_SIRUP', 'ml', 8000, 4000, 22, '14'),
('SS-002', 'Sirup Gula Aren', 'SUSU_SIRUP', 'ml', 1200, 1500, 45, '30'),
('KM-001', 'Cup Dingin 16oz + Lid', 'KEMASAN', 'pcs', 200, 100, 850, '50'),
('KM-002', 'Sedotan Kertas', 'KEMASAN', 'pcs', 150, 200, 250, '100');

INSERT INTO stock_transactions (sku, item_name, tx_type, quantity, tx_date, staff_name, note)
SELECT * FROM (
    SELECT 'KP-001' AS sku, 'Biji Kopi Arabika Gayo' AS item_name, 'MASUK' AS tx_type, 5000 AS quantity, NOW() - INTERVAL 2 DAY AS tx_date, 'Kiboy' AS staff_name, 'Restock supplier roastery' AS note
    UNION ALL SELECT 'KP-001', 'Biji Kopi Arabika Gayo', 'KELUAR', 500, NOW() - INTERVAL 1 DAY, 'Kiboy', 'Transfer ke hopper bar pagi'
    UNION ALL SELECT 'SS-001', 'Susu UHT Full Cream', 'MASUK', 10000, NOW() - INTERVAL 2 DAY, 'Diky', 'Pembelian grosir mingguan'
    UNION ALL SELECT 'SS-001', 'Susu UHT Full Cream', 'KELUAR', 2000, NOW() - INTERVAL 1 DAY, 'Kiboy', 'Pemakaian shift sore'
    UNION ALL SELECT 'SS-002', 'Sirup Gula Aren', 'MASUK', 2000, NOW() - INTERVAL 3 DAY, 'Diky', 'Supplier sirup lokal'
    UNION ALL SELECT 'SS-002', 'Sirup Gula Aren', 'KELUAR', 800, NOW() - INTERVAL 1 DAY, 'Kiboy', 'Restock bar kopi susu'
    UNION ALL SELECT 'KM-002', 'Sedotan Kertas', 'MASUK', 300, NOW() - INTERVAL 3 DAY, 'Diky', 'Pembelian awal kemasan'
    UNION ALL SELECT 'KM-002', 'Sedotan Kertas', 'KELUAR', 150, NOW() - INTERVAL 1 DAY, 'Kiboy', 'Ambil stok ke meja bar'
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM stock_transactions LIMIT 1);