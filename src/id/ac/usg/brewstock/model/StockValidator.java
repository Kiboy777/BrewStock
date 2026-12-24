package src.id.ac.usg.brewstock.model;

public class StockValidator {
    public void validateMovement(InventoryItem item, TransactionType type,
                                 double qty, Staff staff) throws InsufficientStockException {
        if (item == null) {
            throw new IllegalArgumentException("Barang tidak ditemukan di gudang");
        }
        if (staff == null) {
            throw new IllegalArgumentException("Data petugas wajib diisi");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0");
        }
        if (type == TransactionType.KELUAR && qty > item.getStock()) {
            throw new InsufficientStockException(
                    "Stok " + item.getName() + " tidak mencukupi! Tersedia: "
                            + item.getStock() + " " + item.getUnit()
            );
        }
    }
}