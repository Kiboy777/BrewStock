package src.id.ac.usg.brewstock.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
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
import src.id.ac.usg.brewstock.controller.TransactionController;
import src.id.ac.usg.brewstock.model.InventoryItem;
import src.id.ac.usg.brewstock.model.LowStockAlert;
import src.id.ac.usg.brewstock.model.StockTransaction;
import src.id.ac.usg.brewstock.model.TransactionType;

public class TransactionFormFrame extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final TransactionController controller = new TransactionController();

    private final JComboBox<TransactionType> jenisCombo = new JComboBox<>(TransactionType.values());
    private final JComboBox<InventoryItem> barangCombo = new JComboBox<>();
    private final JTextField qtyField = new JTextField(7);
    private final JTextField idPetugasField = new JTextField("STF01", 6);
    private final JTextField namaPetugasField = new JTextField("Kiboy", 10);
    private final JComboBox<String> roleCombo =
            new JComboBox<>(new String[]{"Head Barista", "Admin Gudang", "Owner", "Barista"});
    private final JTextField catatanField = new JTextField(20);
    private final JComboBox<String> filterCombo =
            new JComboBox<>(new String[]{"SEMUA", "MASUK", "KELUAR"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Jenis", "SKU", "Nama Barang", "Jumlah", "Petugas", "Catatan / Supplier"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public TransactionFormFrame() {
        super("BrewStock - Barang Masuk & Barang Keluar Gudang");
        setLayout(new BorderLayout(8, 8));
        add(buatPanelAtas(), BorderLayout.NORTH);

        tabel.setRowHeight(24);
        tabel.setDefaultRenderer(Object.class, buatRendererJenis());
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(buatPanelFilter(), BorderLayout.SOUTH);

        setSize(960, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        filterCombo.addActionListener(e -> muatRiwayat());
        muatSemua();
    }

    private JPanel buatPanelAtas() {
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris1.add(new JLabel("Jenis:")); baris1.add(jenisCombo);
        baris1.add(new JLabel("Barang:")); baris1.add(barangCombo);
        baris1.add(new JLabel("Jumlah:")); baris1.add(qtyField);

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris2.add(new JLabel("ID Petugas:")); baris2.add(idPetugasField);
        baris2.add(new JLabel("Nama:")); baris2.add(namaPetugasField);
        baris2.add(new JLabel("Peran:")); baris2.add(roleCombo);
        baris2.add(new JLabel("Catatan:")); baris2.add(catatanField);

        JButton btnProses = new JButton("Proses Transaksi");
        btnProses.addActionListener(e -> prosesTransaksi());
        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatSemua());
        baris2.add(btnProses);
        baris2.add(btnMuat);

        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        panel.add(baris1);
        panel.add(baris2);
        return panel;
    }

    private JPanel buatPanelFilter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.add(new JLabel("Filter Riwayat:"));
        panel.add(filterCombo);
        JButton btnExport = new JButton("Export Riwayat CSV");
        btnExport.addActionListener(e -> eksporRiwayat());
        panel.add(btnExport);
        return panel;
    }

    private DefaultTableCellRenderer buatRendererJenis() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(Color.WHITE);
                    if (column == 2) {
                        String jenis = String.valueOf(value);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        c.setForeground("MASUK".equals(jenis) ? new Color(27, 94, 32) : new Color(191, 54, 12));
                    } else {
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                        c.setForeground(new Color(33, 33, 33));
                    }
                }
                return c;
            }
        };
    }

    private void prosesTransaksi() {
        InventoryItem selected = (InventoryItem) barangCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Belum ada data barang di gudang.");
            return;
        }
        try {
            double qty = Double.parseDouble(qtyField.getText().trim().replace(',', '.'));
            TransactionType jenis = (TransactionType) jenisCombo.getSelectedItem();
            StringBuilder alertMsg = new StringBuilder();
            LowStockAlert alert = (nama, sisa, min) -> alertMsg.append("\n\nPERINGATAN STOK MENIPIS!\n")
                    .append(nama).append(" tersisa ").append(sisa)
                    .append(" (batas min: ").append(min).append("). Segera restock!");

            StockTransaction tx;
            if (jenis == TransactionType.MASUK) {
                tx = controller.prosesBarangMasuk(
                        selected.getSku().getValue(), qty, idPetugasField.getText(),
                        namaPetugasField.getText(), String.valueOf(roleCombo.getSelectedItem()),
                        catatanField.getText(), alert
                );
            } else {
                tx = controller.prosesBarangKeluar(
                        selected.getSku().getValue(), qty, idPetugasField.getText(),
                        namaPetugasField.getText(), String.valueOf(roleCombo.getSelectedItem()),
                        catatanField.getText(), alert
                );
            }

            qtyField.setText("");
            catatanField.setText("");
            muatSemua();
            JOptionPane.showMessageDialog(this, tx.getSummary() + alertMsg,
                    "Transaksi Tercatat", alertMsg.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka valid.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaksi Ditolak", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eksporRiwayat() {
        try {
            controller.eksporRiwayatCsv("data/riwayat_transaksi.csv");
            JOptionPane.showMessageDialog(this, "Riwayat diekspor ke data/riwayat_transaksi.csv");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Export", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatSemua() {
        try {
            barangCombo.removeAllItems();
            for (InventoryItem item : controller.semuaBarang()) {
                barangCombo.addItem(item);
            }
            muatRiwayat();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Muat Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatRiwayat() {
        try {
            String f = String.valueOf(filterCombo.getSelectedItem());
            TransactionType filter = "SEMUA".equals(f) ? null : TransactionType.valueOf(f);
            model.setRowCount(0);
            for (StockTransaction tx : controller.riwayatTransaksi(filter)) {
                model.addRow(new Object[]{
                    tx.getTxId(), tx.getTxDate().format(FMT), tx.getType().name(),
                    tx.getSku(), tx.getItemName(), tx.getQuantity(),
                    tx.getStaffName(), tx.getNote()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Muat Riwayat", JOptionPane.ERROR_MESSAGE);
        }
    }
}