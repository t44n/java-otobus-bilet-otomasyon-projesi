package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class AnaMenu extends JFrame {
    private JButton btnKayit;
    private JButton btnGiris;
    private JButton btnProfil;

    // --- LİSTELER VE DEĞİŞKENLER ---
    // Giriş yapan kullanıcının veritaFbanındaki ID numarası burada tutulacak
    public static int aktifKullaniciId = 0;
    public static int aktifKullaniciIndex = -1;
    public static ArrayList<String[]> kayitliKullanicilar = new ArrayList<>();

    public static java.util.ArrayList<Bilet> alinanBiletler = new java.util.ArrayList<>();    public static boolean girisYapildi = false;
    public static String aktifKullaniciAdi = "";

    public AnaMenu() {
        setTitle("Otobüs Otomasyonu - Ana Menü");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        setResizable(false);
        getContentPane().setBackground(new Color(240, 240, 240));

        // Yönetici Butonu
        JButton btnAdmin = new JButton("YÖNETİCİ");
        btnAdmin.setBounds(370, 10, 100, 25);
        btnAdmin.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnAdmin.setBackground(Color.DARK_GRAY);
        btnAdmin.setForeground(Color.WHITE);
        btnAdmin.setFocusPainted(false);
        btnAdmin.addActionListener(e -> {
            // Eğer adminGiris sınıfın varsa burası çalışır
            new adminGiris();
        });
        add(btnAdmin);

        // Başlık
        JLabel lblBaslik = new JLabel("ESEN TURİZM", SwingConstants.CENTER);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBaslik.setForeground(new Color(54, 69, 79));
        lblBaslik.setBounds(50, 30, 400, 40);
        add(lblBaslik);

        // Durum Bilgisi
        JLabel lblDurum;
        if (girisYapildi) {
            lblDurum = new JLabel("Hoşgeldiniz, " + aktifKullaniciAdi, SwingConstants.CENTER);
            lblDurum.setForeground(new Color(34, 139, 34)); // Yeşil
        } else {
            lblDurum = new JLabel("Giriş Yapılmadı (Misafir)", SwingConstants.CENTER);
            lblDurum.setForeground(Color.RED); // Kırmızı
        }
        lblDurum.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblDurum.setBounds(50, 70, 400, 20);
        add(lblDurum);

        // --- BUTON 1: SEFERLERİ GÖR ---
        JButton btnBiletAl = new JButton("SEFERLERİ GÖR & BİLET AL");
        btnBiletAl.setBounds(100, 110, 300, 45);
        btnBiletAl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBiletAl.setBackground(new Color(255, 140, 0));
        btnBiletAl.setForeground(Color.WHITE);
        btnBiletAl.setFocusPainted(false);

        btnBiletAl.addActionListener(e -> {
            // Giriş kontrolü yok, herkes görebilir.
            new SeferListesiEkrani();
            dispose();
        });
        add(btnBiletAl);

        // --- BUTON 2: BİLETLERİM ---
        JButton btnBiletlerim = new JButton("BİLETLERİM");
        btnBiletlerim.setBounds(100, 170, 300, 45);
        btnBiletlerim.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBiletlerim.setBackground(new Color(70, 130, 180));
        btnBiletlerim.setForeground(Color.WHITE);
        btnBiletlerim.setFocusPainted(false);

        btnBiletlerim.addActionListener(e -> {
            if(girisYapildi) {
                new Biletlerim();
            } else {
                JOptionPane.showMessageDialog(AnaMenu.this, "Biletlerinizi görmek için giriş yapmalısınız.");
            }
        });
        add(btnBiletlerim);

        // --- BUTON 3: KAYIT OL ---
        btnKayit = new JButton("KAYIT OL");
        btnKayit.setBounds(100, 230, 140, 40);
        btnKayit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnKayit.setBackground(new Color(60, 179, 113));
        btnKayit.setForeground(Color.WHITE);
        btnKayit.setFocusPainted(false);
        btnKayit.addActionListener(e -> {
            new KayitEkrani();
            dispose();
        });
        add(btnKayit);

        // --- BUTON 4: GİRİŞ YAP ---
        btnGiris = new JButton("GİRİŞ YAP");
        btnGiris.setBounds(260, 230, 140, 40);
        btnGiris.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGiris.setBackground(new Color(100, 149, 237));
        btnGiris.setForeground(Color.WHITE);
        btnGiris.setFocusPainted(false);
        btnGiris.addActionListener(e -> {
            if (girisYapildi) {
                JOptionPane.showMessageDialog(AnaMenu.this, "Zaten giriş yaptınız!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new GirisEkrani();
            dispose();
        });
        add(btnGiris);

        // --- BUTON 5: ÇIKIŞ ---
        JButton btnCikis = new JButton("ÇIKIŞ");
        btnCikis.setBounds(100, 290, 300, 35);
        btnCikis.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCikis.setBackground(new Color(220, 20, 60));
        btnCikis.setForeground(Color.WHITE);
        btnCikis.setFocusPainted(false);

        btnCikis.addActionListener(e -> {
            if (girisYapildi) {
                girisYapildi = false;
                aktifKullaniciAdi = "";
                JOptionPane.showMessageDialog(AnaMenu.this, "Hesaptan çıkış yapıldı.");
                new AnaMenu();
                dispose();
            } else {
                System.exit(0);
            }
        });
        add(btnCikis);

        // --- PROFİL BUTONU ---
        btnProfil = new JButton("Profili Düzenle");
        btnProfil.setBounds(100, 230, 300, 40);
        btnProfil.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnProfil.setBackground(new Color(123, 104, 238));
        btnProfil.setForeground(Color.WHITE);
        btnProfil.setFocusPainted(false);
        btnProfil.setVisible(false);
        btnProfil.addActionListener(e -> {
            if (AnaMenu.girisYapildi) {
                new ProfilEkrani();
            } else {
                JOptionPane.showMessageDialog(AnaMenu.this, "Profilinizi görmek için giriş yapmalısınız!");
            }
        });
        add(btnProfil);

        // --- GÖRÜNÜRLÜK AYARLARI ---
        if (girisYapildi) {
            btnKayit.setVisible(false);
            btnGiris.setVisible(false);
            btnProfil.setVisible(true);
        } else {
            btnKayit.setVisible(true);
            btnGiris.setVisible(true);
            btnProfil.setVisible(false);
        }

        setVisible(true);
    }

    public static void main(String[] args) {

        // --- Veritabanını Kurar ---
        DB.tablolariOlustur();

        // Test kullanıcısı silmek istemedim
        if(kayitliKullanicilar.isEmpty()) {
            kayitliKullanicilar.add(new String[]{"Admin", "User", "admin@gmail.com", "11111111111"});
        }
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {}
        new AnaMenu();
    }
}