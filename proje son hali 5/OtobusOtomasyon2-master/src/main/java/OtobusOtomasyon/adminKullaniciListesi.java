package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class adminKullaniciListesi extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtAra;

    public adminKullaniciListesi() {
        setTitle("Kullanıcı Listesi ve Yönetimi");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- ÜST PANEL (ARAMA / FİLTRELEME) ---
        JPanel pnlUst = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pnlUst.setBackground(new Color(240, 240, 240));

        JLabel lblAra = new JLabel("Kullanıcı Ara (Ad, Soyad veya TC):");
        lblAra.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlUst.add(lblAra);

        txtAra = new JTextField(20);
        pnlUst.add(txtAra);

        JButton btnAra = new JButton("ARA / FİLTRELE");
        btnAra.setBackground(new Color(100, 149, 237));
        btnAra.setForeground(Color.WHITE);
        btnAra.addActionListener(e -> listeyiDoldur(txtAra.getText()));
        pnlUst.add(btnAra);

        JButton btnTumu = new JButton("Tümünü Göster");
        btnTumu.addActionListener(e -> {
            txtAra.setText("");
            listeyiDoldur("");
        });
        pnlUst.add(btnTumu);

        // Geri Butonu
        JButton btnGeri = new JButton("<< Geri Dön");
        btnGeri.setBackground(Color.RED);
        btnGeri.setForeground(Color.WHITE);
        btnGeri.addActionListener(e -> dispose()); // Sadece bu pencereyi kapatır
        pnlUst.add(btnGeri);

        add(pnlUst, BorderLayout.NORTH);

        // --- ORTA PANEL (TABLO) ---
        // Sütunlar
        String[] kolonlar = {"ID", "Ad", "Soyad", "Email", "TC No", "Şifre"};

        // Tablo Modeli (Düzenlenemez olsun)
        model = new DefaultTableModel(null, kolonlar) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // --- ALT PANEL (SİLME İŞLEMİ) ---
        JPanel pnlAlt = new JPanel();
        JButton btnSil = new JButton("Seçili Kullanıcıyı SİL");
        btnSil.setBackground(new Color(178, 34, 34)); // Firebrick Kırmızısı
        btnSil.setForeground(Color.WHITE);
        btnSil.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnSil.addActionListener(e -> kullaniciSil());

        pnlAlt.add(btnSil);
        add(pnlAlt, BorderLayout.SOUTH);

        // Başlangıçta listeyi doldur
        listeyiDoldur("");

        setVisible(true);
    }

    // --- VERİTABANINDAN ÇEKME VE FİLTRELEME ---
    private void listeyiDoldur(String aranan) {
        model.setRowCount(0); // Tabloyu temizle

        String sql = "SELECT * FROM kullanicilar";

        // Eğer arama kutusu doluysa SQL sorgusunu değiştir
        if (!aranan.isEmpty()) {
            sql += " WHERE ad LIKE ? OR soyad LIKE ? OR tc LIKE ?";
        }

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Parametreleri ata (SQL Injection koruması)
            if (!aranan.isEmpty()) {
                String aramaKelimesi = "%" + aranan + "%"; // Başı ve sonu ne olursa olsun içeriyorsa bul
                pstmt.setString(1, aramaKelimesi);
                pstmt.setString(2, aramaKelimesi);
                pstmt.setString(3, aramaKelimesi);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("ad"),
                        rs.getString("soyad"),
                        rs.getString("email"),
                        rs.getString("tc"),
                        rs.getString("sifre"), // Şifreyi de admin görsün diye ekledik

                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Veri getirme hatası: " + e.getMessage());
        }
    }

    // --- KULLANICI SİLME (DÜZELTİLMİŞ HALİ) ---
    private void kullaniciSil() {
        int seciliSatir = table.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek kullanıcıyı seçiniz.");
            return;
        }

        // Tablodan ID ve İsim bilgisini alıyoruz
        int id = (int) model.getValueAt(seciliSatir, 0);
        String adSoyad = model.getValueAt(seciliSatir, 1) + " " + model.getValueAt(seciliSatir, 2);

        // --- ROL KONTROLÜNÜ KALDIRDIK ---
        // Çünkü listedeki herkes zaten müşteri. Admin bu listede yok.

        int onay = JOptionPane.showConfirmDialog(this,
                adSoyad + " adlı kullanıcıyı silmek istediğinize emin misiniz?\nBu işlem geri alınamaz!",
                "Kullanıcı Silme", JOptionPane.YES_NO_OPTION);

        if (onay == JOptionPane.YES_OPTION) {
            try (Connection conn = DB.baglan();
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM kullanicilar WHERE id = ?")) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Kullanıcı silindi.");

                // Listeyi yenile (Arama kutusunda yazı varsa ona göre, yoksa hepsini getir)
                listeyiDoldur(txtAra.getText());

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
            }
        }
    }
}
