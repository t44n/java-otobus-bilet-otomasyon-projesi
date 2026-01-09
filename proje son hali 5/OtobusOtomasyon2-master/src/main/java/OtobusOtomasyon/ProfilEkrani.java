package OtobusOtomasyon;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfilEkrani extends JFrame {
    private JTextField txtAd, txtSoyad, txtEmail, txtTC, txtSifre;
    private JButton btnGuncelle;

    public ProfilEkrani() {
        setTitle("Profil Düzenleme");
        setSize(400, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- AD ---
        JLabel lblAd = new JLabel("Ad:");
        lblAd.setBounds(50, 30, 100, 25);
        add(lblAd);

        txtAd = new JTextField();
        txtAd.setBounds(150, 30, 180, 25);
        add(txtAd);

        // --- SOYAD ---
        JLabel lblSoyad = new JLabel("Soyad:");
        lblSoyad.setBounds(50, 70, 100, 25);
        add(lblSoyad);

        txtSoyad = new JTextField();
        txtSoyad.setBounds(150, 70, 180, 25);
        add(txtSoyad);

        // --- EMAIL ---
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 110, 100, 25);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 110, 180, 25);
        add(txtEmail);

        // --- ŞİFRE ---
        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setBounds(50, 150, 100, 25);
        add(lblSifre);

        // Kullanıcı şifresini görüp düzeltsin diye normal Text Field yaptık
        txtSifre = new JTextField();
        txtSifre.setBounds(150, 150, 180, 25);
        add(txtSifre);

        // --- TC NO (KİLİTLİ) ---
        JLabel lblTC = new JLabel("TC No:");
        lblTC.setBounds(50, 190, 100, 25);
        add(lblTC);

        txtTC = new JTextField();
        txtTC.setBounds(150, 190, 180, 25);
        txtTC.setEditable(false); // TC değiştirilemez
        txtTC.setBackground(new java.awt.Color(230, 230, 230));
        add(txtTC);

        JLabel lblBilgi = new JLabel("* TC Kimlik Numarası değiştirilemez.");
        lblBilgi.setFont(new java.awt.Font("Segoe UI", java.awt.Font.ITALIC, 10));
        lblBilgi.setForeground(java.awt.Color.RED);
        lblBilgi.setBounds(150, 220, 200, 20);
        add(lblBilgi);

        // --- GÜNCELLE BUTONU ---
        btnGuncelle = new JButton("GÜNCELLE");
        btnGuncelle.setBounds(150, 260, 180, 35);
        add(btnGuncelle);

        // Verileri getir
        bilgileriGetir();

        // Buton Olayı
        btnGuncelle.addActionListener((ActionEvent e) -> {
            bilgileriGuncelle();
        });

        setVisible(true);
    }

    // --- VERİLERİ GETİR ---
    private void bilgileriGetir() {
        String sql = "SELECT * FROM kullanicilar WHERE id = ?";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, AnaMenu.aktifKullaniciId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                txtAd.setText(rs.getString("ad"));
                txtSoyad.setText(rs.getString("soyad"));
                txtEmail.setText(rs.getString("email"));
                txtTC.setText(rs.getString("tc"));
                txtSifre.setText(rs.getString("sifre")); //
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Bilgiler yüklenemedi: " + e.getMessage());
        }
    }

    // --- GÜNCELLEME İŞLEMİ ---
    private void bilgileriGuncelle() {
        String yeniAd = txtAd.getText();
        String yeniSoyad = txtSoyad.getText();
        String yeniEmail = txtEmail.getText();
        String yeniSifre = txtSifre.getText();

        if (yeniAd.isEmpty() || yeniSoyad.isEmpty() || yeniEmail.isEmpty() || yeniSifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen boş alan bırakmayınız.");
            return;
        }

        // SQL Güncellendi !!!
        String sql = "UPDATE kullanicilar SET ad = ?, soyad = ?, email = ?, sifre = ? WHERE id = ?";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, yeniAd);
            pstmt.setString(2, yeniSoyad);
            pstmt.setString(3, yeniEmail);
            pstmt.setString(4, yeniSifre);
            pstmt.setInt(5, AnaMenu.aktifKullaniciId);

            int sonuc = pstmt.executeUpdate();

            if (sonuc > 0) {
                JOptionPane.showMessageDialog(this, "Profiliniz güncellendi!");

                // Ana Menüdeki ismi güncelleme işlemi
                AnaMenu.aktifKullaniciAdi = yeniAd + " " + yeniSoyad;

                // Pencereleri yenileme işlemi
                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof AnaMenu) window.dispose();
                }
                new AnaMenu();
                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme başarısız oldu.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }
}