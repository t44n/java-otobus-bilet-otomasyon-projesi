package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class adminYetkiliPanel extends JFrame {

    public adminYetkiliPanel() {
        setTitle("Admin Ana Kontrol Paneli");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- ÜST BAŞLIK ---
        JPanel pnlBaslik = new JPanel();
        pnlBaslik.setBackground(new Color(54, 69, 79));
        pnlBaslik.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel lblBaslik = new JLabel("YÖNETİCİ PANELİ", SwingConstants.CENTER);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBaslik.setForeground(Color.WHITE);
        pnlBaslik.add(lblBaslik);

        add(pnlBaslik, BorderLayout.NORTH);

        // --- ORTA BUTONLAR ---
        JPanel pnlButonlar = new JPanel(new GridLayout(3, 1, 15, 15));
        pnlButonlar.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 1. BUTON: SEFER YÖNETİMİ
        JButton btnSeferYonetim = new JButton("Sefer ve Otobüs İşlemleri");
        btnSeferYonetim.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSeferYonetim.setBackground(new Color(46, 139, 87)); // Yeşil
        btnSeferYonetim.setForeground(Color.WHITE);
        btnSeferYonetim.setFocusPainted(false);

        btnSeferYonetim.addActionListener(e -> {
            new adminSefer();
        });

        // 2. BUTON: KULLANICI LİSTESİ (ARTIK AKTİF!)
        JButton btnKullaniciYonetim = new JButton("Kullanıcı Listesi / Düzenle");
        btnKullaniciYonetim.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Yazıyı kalın yaptık
        btnKullaniciYonetim.setBackground(new Color(70, 130, 180)); // Çelik Mavisi
        btnKullaniciYonetim.setForeground(Color.WHITE);

        btnKullaniciYonetim.addActionListener(e -> {
            new adminKullaniciListesi(); // Yeni ekranı açıyoruz
        });

        // 3. BUTON: ÇIKIŞ
        JButton btnCikis = new JButton("Güvenli Çıkış");
        btnCikis.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCikis.setBackground(new Color(220, 20, 60));
        btnCikis.setForeground(Color.WHITE);

        btnCikis.addActionListener(e -> {
            new AnaMenu(); // Ana menüye dönme eventi
            dispose();
        });

        pnlButonlar.add(btnSeferYonetim);
        pnlButonlar.add(btnKullaniciYonetim);
        pnlButonlar.add(btnCikis);

        add(pnlButonlar, BorderLayout.CENTER);

        setVisible(true);
    }
}