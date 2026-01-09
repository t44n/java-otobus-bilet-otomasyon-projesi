package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*; // Renkler için gerekli
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class KayitEkrani extends JFrame {
    private JTextField txtAd, txtSoyad, txtEmail, txtTC;
    private JPasswordField txtSifre;
    private JButton btnKayitOl, btnGeri; // Geri butonu tanımlandı

    public KayitEkrani() {
        setTitle("Kayıt Ol");
        setSize(400, 450);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- BİLEŞENLER ---
        JLabel lblAd = new JLabel("Ad:");
        lblAd.setBounds(50, 30, 100, 25);
        add(lblAd);

        txtAd = new JTextField();
        txtAd.setBounds(150, 30, 150, 25);
        add(txtAd);

        JLabel lblSoyad = new JLabel("Soyad:");
        lblSoyad.setBounds(50, 70, 100, 25);
        add(lblSoyad);

        txtSoyad = new JTextField();
        txtSoyad.setBounds(150, 70, 150, 25);
        add(txtSoyad);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 110, 100, 25);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 110, 150, 25);
        add(txtEmail);

        JLabel lblTC = new JLabel("TC No:");
        lblTC.setBounds(50, 150, 100, 25);
        add(lblTC);

        txtTC = new JTextField();
        txtTC.setBounds(150, 150, 150, 25);

        txtTC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                if(txtTC.getText().length() >= 11 || !Character.isDigit(evt.getKeyChar())) {
                    evt.consume();
                }
            }
        });
        add(txtTC);

        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setBounds(50, 190, 100, 25);
        add(lblSifre);

        txtSifre = new JPasswordField();
        txtSifre.setBounds(150, 190, 150, 25);
        add(txtSifre);

        // --- GERİ BUTONU ---
        btnGeri = new JButton("<< Geri");
        btnGeri.setBounds(40, 240, 100, 30); // Sol tarafa koyduk
        btnGeri.setBackground(new Color(220, 20, 60));
        btnGeri.setForeground(Color.WHITE);
        add(btnGeri);

        btnGeri.addActionListener(e -> {
            new AnaMenu(); // Ana menüyü aç
            dispose();     // Bu ekranı kapat
        });

        // --- KAYIT BUTONU  ---
        btnKayitOl = new JButton("Kayıt Ol");
        btnKayitOl.setBounds(160, 240, 140, 30); // Sağ tarafa koyduk
        btnKayitOl.setBackground(new Color(60, 179, 113));
        btnKayitOl.setForeground(Color.WHITE);
        add(btnKayitOl);

        btnKayitOl.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                veritabaniIleKaydet();
            }
        });

        setVisible(true);
    }

    private void veritabaniIleKaydet() {
        String ad = txtAd.getText();
        String soyad = txtSoyad.getText();
        String email = txtEmail.getText();
        String tc = txtTC.getText();
        String sifre = new String(txtSifre.getPassword());

        // 1. Boşluk Kontrolü
        if(ad.isEmpty() || soyad.isEmpty() || email.isEmpty() || tc.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurunuz!");
            return;
        }

        // 2. TC Kontrolü
        if(tc.length() != 11) {
            JOptionPane.showMessageDialog(this, "TC Kimlik No 11 haneli olmalıdır!");
            return;
        }

        // 3. VERİTABANINA KAYIT
        String sql = "INSERT INTO kullanicilar(ad, soyad, email, tc, sifre, rol) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ad);
            pstmt.setString(2, soyad);
            pstmt.setString(3, email);
            pstmt.setString(4, tc);
            pstmt.setString(5, sifre);
            pstmt.setString(6, "user");

            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Kayıt Başarılı! Şimdi giriş yapabilirsiniz.");

            new AnaMenu();
            dispose();

        } catch (SQLException ex) {
            if(ex.getMessage().contains("UNIQUE constraint failed")) {
                JOptionPane.showMessageDialog(this, "Bu TC Kimlik No ile zaten kayıt var!", "Hata", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Veritabanı Hatası: " + ex.getMessage());
            }
        }
    }
}