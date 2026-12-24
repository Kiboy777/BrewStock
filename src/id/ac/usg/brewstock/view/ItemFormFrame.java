package src.id.ac.usg.brewstock.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import src.id.ac.usg.brewstock.controller.InventoryController;
import src.id.ac.usg.brewstock.model.InventoryItem;

public class ItemFormFrame extends JFrame {
    private final InventoryController controller = new InventoryController();
    private List<InventoryItem> currentItems = new ArrayList<>();

    private final JTextField skuField = new JTextField(8);
    private final JTextField namaField = new JTextField(16);
    private final JComboBox<String> kategoriCombo =
            new JComboBox<>(new String[]{"BIJI_KOPI", "SUSU_SIRUP", "KEMASAN"});
    private final JTextField satuanField = new JTextField(6);
    private final JTextField stokField = new JTextField(7);
    private final JTextField minStokField = new JTextField(7);
    private final JTextField hargaField = new JTextField(8);
    private final JLabel extraLabel = new JLabel("Origin Kopi:");
    private final JTextField extraField = new JTextField(10);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"SKU", "Nama Barang", "Kategori", "Stok", "Min.", "Satuan", "Harga/Unit", "Detail", "Rekom. Restock", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public ItemFormFrame() {
        super("BrewStock - Master Barang Gudang");
        setLayout(new BorderLayout(8, 8));
        add(buatPanelForm(), BorderLayout.NORTH);

        tabel.setRowHeight(24);
        tabel.setDefaultRenderer(Object.class, buatRendererStatus());
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        setSize(980, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        kategoriCombo.addActionListener(e -> perbaruiLabelExtra());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int row = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < currentItems.size()) {
                isiFormDariItem(currentItems.get(row));
            }
        });

        perbaruiLabelExtra();
        muatUlang();
    }

    private JPanel buatPanelForm() {
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris1.add(new JLabel("SKU:")); baris1.add(skuField);
        baris1.add(new JLabel("Nama:")); baris1.add(namaField);
        baris1.add(new JLabel("Kategori:")); baris1.add(kategoriCombo);
        baris1.add(new JLabel("Satuan:")); baris1.add(satuanField);

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris2.add(new JLabel("Stok:")); baris2.add(stokField);
        baris2.add(new JLabel("Min. Stok:")); baris2.add(minStokField);
        baris2.add(new JLabel("Harga/Unit (Rp):")); baris2.add(hargaField);
        baris2.add(extraLabel); baris2.add(extraField);

        JButton btnTambah = new JButton("Tambah");
        btnTambah.addActionListener(e -> tambahBarang());
        JButton btnUbah = new JButton("Ubah");
        btnUbah.addActionListener(e -> ubahBarang());
        JButton btnHapus = new JButton("Hapus");
        btnHapus.addActionListener(e -> hapusBarang());
        JButton btnBersih = new JButton("Bersihkan");
        btnBersih.addActionListener(e -> bersihkanForm());
        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatUlang());
        JButton btnCsv = new JButton("Export CSV");
        btnCsv.addActionListener(e -> eksporCsv());
        JButton btnDat = new JButton("Backup .dat");
        btnDat.addActionListener(e -> backupDat());

        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        baris3.add(btnTambah); baris3.add(btnUbah); baris3.add(btnHapus);
        baris3.add(btnBersih); baris3.add(btnMuat); baris3.add(btnCsv); baris3.add(btnDat);

        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        panel.add(baris1);
        panel.add(baris2);
        panel.add(baris3);
        return panel;
    }

    private DefaultTableCellRenderer buatRendererStatus() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(table.getValueAt(row, 9));
                if (!isSelected) {
                    if ("MENIPIS".equals(status)) {
                        c.setBackground(new Color(255, 235, 238));
                        c.setForeground(new Color(183, 28, 28));
                        c.setFont(c.getFont().deriveFont(column == 9 ? Font.BOLD : Font.PLAIN));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(new Color(33, 33, 33));
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    }
                }
                return c;
            }
        };
    }

    private void perbaruiLabelExtra() {
        String cat = String.valueOf(kategoriCombo.getSelectedItem());
        switch (cat) {
            case "BIJI_KOPI" -> extraLabel.setText("Origin Kopi:");
            case "SUSU_SIRUP" -> extraLabel.setText("Masa Simpan (hari):");
            case "KEMASAN" -> extraLabel.setText("Isi per Pack:");
            default -> extraLabel.setText("Detail:");
        }
    }

    private void isiFormDariItem(InventoryItem item) {
        skuField.setText(item.getSku().getValue());
        namaField.setText(item.getName());
        kategoriCombo.setSelectedItem(item.getCategory());
        satuanField.setText(item.getUnit());
        stokField.setText(String.valueOf(item.getStock()));
        minStokField.setText(String.valueOf(item.getMinStock()));
        hargaField.setText(String.valueOf(item.getUnitPrice()));
        extraField.setText(item.getExtraDetail());
    }

    private void bersihkanForm() {
        skuField.setText(""); namaField.setText(""); satuanField.setText("");
        stokField.setText(""); minStokField.setText(""); hargaField.setText("");
        extraField.setText(""); tabel.clearSelection();
    }

    private double parseAngka(JTextField field, String label) {
        try {
            return Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " harus berupa angka valid");
        }
    }

    private String formatRp(double val) {
        return "Rp " + String.format(Locale.US, "%,.0f", val).replace(',', '.');
    }

    private void tambahBarang() {
        try {
            controller.tambahBarang(
                    String.valueOf(kategoriCombo.getSelectedItem()),
                    skuField.getText(), namaField.getText(), satuanField.getText(),
                    parseAngka(stokField, "Stok"),
                    parseAngka(minStokField, "Stok minimum"),
                    parseAngka(hargaField, "Harga satuan"),
                    extraField.getText()
            );
            muatUlang();
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan ke gudang.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Tambah", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahBarang() {
        try {
            controller.ubahBarang(
                    String.valueOf(kategoriCombo.getSelectedItem()),
                    skuField.getText(), namaField.getText(), satuanField.getText(),
                    parseAngka(stokField, "Stok"),
                    parseAngka(minStokField, "Stok minimum"),
                    parseAngka(hargaField, "Harga satuan"),
                    extraField.getText()
            );
            muatUlang();
            JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusBarang() {
        String sku = skuField.getText().trim();
        if (sku.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang atau isi SKU terlebih dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(
                this,
                "Hapus barang " + sku + " beserta riwayat transaksinya?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            controller.hapusBarang(sku);
            bersihkanForm();
            muatUlang();
            JOptionPane.showMessageDialog(this, "Barang berhasil dihapus.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporCsv() {
        try {
            controller.eksporStokCsv("data/stok_gudang.csv");
            JOptionPane.showMessageDialog(this, "Data stok diekspor ke data/stok_gudang.csv");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Export CSV", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backupDat() {
        try {
            controller.backupDat("data/stok_gudang.dat");
            JOptionPane.showMessageDialog(this, "Backup tersimpan di data/stok_gudang.dat");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Backup", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatUlang() {
        try {
            currentItems = controller.semuaBarang();
            model.setRowCount(0);
            for (InventoryItem item : currentItems) {
                model.addRow(new Object[]{
                    item.getSku().getValue(),
                    item.getName(),
                    item.getCategory(),
                    item.getStock(),
                    item.getMinStock(),
                    item.getUnit(),
                    formatRp(item.getUnitPrice()),
                    item.getExtraDetail(),
                    item.calculateReorderQty() + " " + item.getUnit(),
                    item.isLowStock() ? "MENIPIS" : "AMAN"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Muat Data", JOptionPane.ERROR_MESSAGE);
        }
    }
}