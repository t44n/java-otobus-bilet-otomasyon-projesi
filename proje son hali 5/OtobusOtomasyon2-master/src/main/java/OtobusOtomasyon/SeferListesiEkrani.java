package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SeferListesiEkrani extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> cmbKalkis, cmbVaris;
    private String[] sehirler = {"Tümü", "İstanbul", "Ankara", "İzmir", "Antalya", "Bursa", "Trabzon", "Adana", "Konya"};

    public SeferListesiEkrani() {
        setTitle("Sefer Listesi");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- ÜST PANEL (FİLTRELEME) ---
        JPanel pnlUst = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pnlUst.setBackground(new Color(230, 240, 250));

        pnlUst.add(new JLabel("Kalkış:"));
        cmbKalkis = new JComboBox<>(sehirler);
        pnlUst.add(cmbKalkis);

        pnlUst.add(new JLabel("Varış:"));
        cmbVaris = new JComboBox<>(sehirler);
        pnlUst.add(cmbVaris);

        JButton btnAra = new JButton("Sefer Ara");
        pnlUst.add(btnAra);

        JButton btnTumu = new JButton("Tümünü Göster");
        pnlUst.add(btnTumu);

        // Ana Menüye Dön
        JButton btnGeri = new JButton("Ana Menü");
        btnGeri.setBackground(Color.RED);
        btnGeri.setForeground(Color.WHITE);
        btnGeri.addActionListener(e -> {
            new AnaMenu();
            dispose();
        });
        pnlUst.add(btnGeri);

        add(pnlUst, BorderLayout.NORTH);

        // --- ORTA PANEL (TABLO) ---
        String[] kolonlar = {"ID", "Sefer No", "Kalkış", "Varış", "Tarih", "Saat", "Fiyat", "Araç Tipi", "Plaka", "Marka", "Mesafe"};

        model = new DefaultTableModel(null, kolonlar) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // --- ALT PANEL (İŞLEM BUTONLARI) ---
        JPanel pnlAlt = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Ortaya hizaladık
        pnlAlt.setBackground(Color.WHITE);

        // 1. BUTON: SEÇİMİ TEMİZLE (İstediğin Özellik)
        JButton btnVazgec = new JButton("Seçimi Temizle");
        btnVazgec.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVazgec.setBackground(new Color(255, 140, 0));
        btnVazgec.setForeground(Color.WHITE);
        btnVazgec.setPreferredSize(new Dimension(150, 40));

        btnVazgec.addActionListener(e -> {
            table.clearSelection(); // Tablodaki seçimi kaldırır
        });
        pnlAlt.add(btnVazgec);

        // 2. BUTON: BİLET AL
        JButton btnSec = new JButton("SEÇİLEN SEFERDEN BİLET AL >");
        btnSec.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSec.setBackground(new Color(46, 139, 87));
        btnSec.setForeground(Color.WHITE);
        btnSec.setPreferredSize(new Dimension(250, 40));

        pnlAlt.add(btnSec);
        add(pnlAlt, BorderLayout.SOUTH);

        // --- DİĞER AKSİYONLAR ---
        btnAra.addActionListener(e -> listeyiDoldur((String)cmbKalkis.getSelectedItem(), (String)cmbVaris.getSelectedItem()));
        btnTumu.addActionListener(e -> listeyiDoldur("Tümü", "Tümü"));

        // Seç Butonu Mantığı
        btnSec.addActionListener(e -> {
            int seciliSatir = table.getSelectedRow();
            if (seciliSatir == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen tablodan bir sefer seçiniz!");
                return;
            }

            // Verileri al
            int id = (int) model.getValueAt(seciliSatir, 0);
            String no = (String) model.getValueAt(seciliSatir, 1);
            String kalkis = (String) model.getValueAt(seciliSatir, 2);
            String varis = (String) model.getValueAt(seciliSatir, 3);
            String tarih = (String) model.getValueAt(seciliSatir, 4);
            String saat = (String) model.getValueAt(seciliSatir, 5);
            double fiyat = (double) model.getValueAt(seciliSatir, 6);
            String tip = (String) model.getValueAt(seciliSatir, 7);
            String plaka = (String) model.getValueAt(seciliSatir, 8);
            String marka = (String) model.getValueAt(seciliSatir, 9);
            int mesafe = (int) model.getValueAt(seciliSatir, 10);

            Sefer secilenSefer = new Sefer(id, no, kalkis, varis, tarih, saat, fiyat, mesafe, plaka, marka, tip);

            new KoltukSecimEkrani(secilenSefer);
            dispose();
        });

        listeyiDoldur("Tümü", "Tümü");
        setVisible(true);
    }

    private void listeyiDoldur(String kalkis, String varis) {
        model.setRowCount(0);
        String sql = "SELECT * FROM seferler";

        boolean filtreVar = !kalkis.equals("Tümü") && !varis.equals("Tümü");
        if (filtreVar) {
            sql += " WHERE kalkis = ? AND varis = ?";
        } else if (!kalkis.equals("Tümü")) {
            sql += " WHERE kalkis = ?";
        } else if (!varis.equals("Tümü")) {
            sql += " WHERE varis = ?";
        }

        sql += " ORDER BY id DESC";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (filtreVar) {
                pstmt.setString(1, kalkis);
                pstmt.setString(2, varis);
            } else if (!kalkis.equals("Tümü")) {
                pstmt.setString(1, kalkis);
            } else if (!varis.equals("Tümü")) {
                pstmt.setString(1, varis);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("sefer_no"),
                        rs.getString("kalkis"),
                        rs.getString("varis"),
                        rs.getString("tarih"),
                        rs.getString("saat"),
                        rs.getDouble("fiyat"),
                        rs.getString("tip"),
                        rs.getString("plaka"),
                        rs.getString("marka"),
                        rs.getInt("mesafe")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}