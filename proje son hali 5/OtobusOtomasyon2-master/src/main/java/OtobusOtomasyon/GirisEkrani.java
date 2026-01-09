package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*; // Renkler için
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GirisEkrani extends JFrame {
    private JTextField txtEmail;
    private JPasswordField txtSifre;
    private JButton btnGiris, btnGeri; // Geri butonu eklendi

    public GirisEkrani() {
        setTitle("Giriş Yap");
        setSize(350, 250);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(30, 40, 80, 25);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(100, 40, 180, 25);
        add(txtEmail);

        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setBounds(30, 80, 80, 25);
        add(lblSifre);

        txtSifre = new JPasswordField();
        txtSifre.setBounds(100, 80, 180, 25);
        add(txtSifre);

        // --- GERİ BUTONU (YENİ) ---
        btnGeri = new JButton("Geri");
        btnGeri.setBounds(40, 130, 90, 30); // Sol tarafa
        btnGeri.setBackground(new Color(220, 20, 60));
        btnGeri.setForeground(Color.WHITE);
        add(btnGeri);

        btnGeri.addActionListener(e -> {
            new AnaMenu();
            dispose();
        });

        // --- GİRİŞ BUTONU ---
        btnGiris = new JButton("Giriş Yap");
        btnGiris.setBounds(150, 130, 130, 30); // Sağ tarafa kaydırıldı
        btnGiris.setBackground(new Color(100, 149, 237));
        btnGiris.setForeground(Color.WHITE);
        add(btnGiris);

        btnGiris.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                veritabaniIleGirisYap();
            }
        });

        setVisible(true);
    }

    private void veritabaniIleGirisYap() {
        String email = txtEmail.getText();
        String sifre = new String(txtSifre.getPassword());

        if (email.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurunuz.");
            return;
        }

        // SQL SORGUSU
        String sql = "SELECT * FROM kullanicilar WHERE email = ? AND sifre = ?";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, sifre);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Giriş Başarılı
                String ad = rs.getString("ad");
                String soyad = rs.getString("soyad");
                String tc = rs.getString("tc");
                String rol = rs.getString("rol");
                int id = rs.getInt("id");

                // Ana Menü güncellemeleri
                AnaMenu.girisYapildi = true;
                AnaMenu.aktifKullaniciAdi = ad + " " + soyad;
                AnaMenu.aktifKullaniciId = id;

                // Geçici liste güncellemesi (Profil için)
                AnaMenu.kayitliKullanicilar.clear();
                AnaMenu.kayitliKullanicilar.add(new String[]{ad, soyad, email, tc});
                AnaMenu.aktifKullaniciIndex = 0;

                JOptionPane.showMessageDialog(this, "Giriş Başarılı! Hoşgeldin " + ad);

                new AnaMenu();
                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Hatalı Email veya Şifre!", "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Veritabanı Hatası: " + ex.getMessage());
        }
    }
}