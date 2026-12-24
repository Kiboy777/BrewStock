package src.id.ac.usg.brewstock.app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import src.id.ac.usg.brewstock.controller.InventoryController;
import src.id.ac.usg.brewstock.controller.TransactionController;
import src.id.ac.usg.brewstock.view.ItemFormFrame;
import src.id.ac.usg.brewstock.view.TransactionFormFrame;

public class BrewStockApp extends JFrame {
    private final InventoryController invController = new InventoryController();
    private final TransactionController txController = new TransactionController();

    private final JLabel lblTotalBarang = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblMenipis = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblNilaiStok = new JLabel("-", SwingConstants.CENTER);
    private final JLabel lblTotalTx = new JLabel("-", SwingConstants.CENTER);

    public BrewStockApp() {
        super("BrewStock - Break; Coffee Warehouse");
        setJMenuBar(buatMenuBar());
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(255, 248, 235));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatPanelKpi(), BorderLayout.CENTER);
        add(buatPanelAksi(), BorderLayout.SOUTH);

        setSize(680, 340);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                muatRingkasan();
            }
        });

        muatRingkasan();
    }

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu menuModul = new JMenu("Modul");
        JMenuItem itemMaster = new JMenuItem("Master Barang Gudang");
        itemMaster.addActionListener(e -> new ItemFormFrame().setVisible(true));
        JMenuItem itemTx = new JMenuItem("Barang Masuk & Keluar");
        itemTx.addActionListener(e -> new TransactionFormFrame().setVisible(true));
        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> System.exit(0));

        menuModul.add(itemMaster);
        menuModul.add(itemTx);
        menuModul.addSeparator();
        menuModul.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "BrewStock - Sistem Inventaris Gudang Break; Coffee\n"
                        + "Arsitektur: Java Swing + MVC + DAO + Singleton + Factory + ACID MySQL\n"
                        + "JDK Aktif: " + System.getProperty("java.version"),
                "Tentang BrewStock",
                JOptionPane.INFORMATION_MESSAGE
        ));
        menuBantuan.add(itemTentang);

        bar.add(menuModul);
        bar.add(menuBantuan);
        return bar;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(new Color(62, 39, 35));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("BrewStock", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(255, 248, 235));

        JLabel subtitle = new JLabel("Sistem Inventaris Barang Masuk & Keluar Gudang — Break; Coffee", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(215, 204, 200));

        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JPanel buatPanelKpi() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(4, 18, 4, 18));

        grid.add(buatKartu("Total Jenis Barang", lblTotalBarang, new Color(62, 39, 35)));
        grid.add(buatKartu("Stok Menipis", lblMenipis, new Color(183, 28, 28)));
        grid.add(buatKartu("Total Nilai Stok Gudang", lblNilaiStok, new Color(27, 94, 32)));
        grid.add(buatKartu("Total Transaksi Masuk/Keluar", lblTotalTx, new Color(109, 76, 65)));
        return grid;
    }

    private JPanel buatKartu(String judul, JLabel nilaiLabel, Color warnaAngka) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 204, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJudul.setForeground(new Color(93, 64, 55));

        nilaiLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        nilaiLabel.setForeground(warnaAngka);

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(nilaiLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelAksi() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        panel.setOpaque(false);

        JButton btnMaster = new JButton("Kelola Barang Gudang");
        btnMaster.addActionListener(e -> new ItemFormFrame().setVisible(true));
        JButton btnTx = new JButton("Input Barang Masuk / Keluar");
        btnTx.addActionListener(e -> new TransactionFormFrame().setVisible(true));
        JButton btnRefresh = new JButton("Refresh Ringkasan");
        btnRefresh.addActionListener(e -> muatRingkasan());

        panel.add(btnMaster);
        panel.add(btnTx);
        panel.add(btnRefresh);
        return panel;
    }

    private void muatRingkasan() {
        try {
            int total = invController.semuaBarang().size();
            int menipis = invController.hitungStokMenipis();
            double nilai = invController.hitungTotalNilaiStok();
            int tx = txController.riwayatTransaksi(null).size();

            lblTotalBarang.setText(total + " item");
            lblMenipis.setText(menipis + " item");
            lblNilaiStok.setText("Rp " + String.format(Locale.US, "%,.0f", nilai).replace(',', '.'));
            lblTotalTx.setText(tx + " log");
        } catch (Exception ex) {
            lblTotalBarang.setText("Err DB");
            lblMenipis.setText("-");
            lblNilaiStok.setText("-");
            lblTotalTx.setText("-");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BrewStockApp().setVisible(true));
    }
}