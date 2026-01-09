package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class YolcuBilgileriEkrani extends JFrame {

    private List<JTextField> adList = new ArrayList<>();
    private List<JTextField> soyadList = new ArrayList<>();
    private List<JTextField> tcList = new ArrayList<>();
    private List<JComboBox<String>> cinsiyetList = new ArrayList<>();

    private List<Integer> koltuklar;
    private int toplamTutar;
    private String seferBilgisi;

    private String ilkAdSoyad = "";
    private String ilkTc = ""; // TC bilgisini tutacak

    public YolcuBilgileriEkrani(List<Integer> secilenKoltuklar, String seferBilgisi, int toplamTutar) {
        this.koltuklar = secilenKoltuklar;
        this.seferBilgisi = seferBilgisi;
        this.toplamTutar = toplamTutar;

        // Giriş yapılmışsa veritabanından İsim ve TC'yi çekiyoruz
        if (AnaMenu.girisYapildi && AnaMenu.aktifKullaniciId != 0) {
            this.ilkAdSoyad = AnaMenu.aktifKullaniciAdi;
            this.ilkTc = tcGetir(AnaMenu.aktifKullaniciId); // TC'yi veritabanından bul
        }

        baslatArayuz();
    }

    // Manuel veri girişi
    public YolcuBilgileriEkrani(List<Integer> secilenKoltuklar, String seferBilgisi, int toplamTutar, String adSoyad, String tc) {
        this.koltuklar = secilenKoltuklar;
        this.seferBilgisi = seferBilgisi;
        this.toplamTutar = toplamTutar;
        this.ilkAdSoyad = adSoyad;
        this.ilkTc = tc;

        baslatArayuz();
    }

    // --- ID'den TC BULAN METOT ---
    private String tcGetir(int id) {
        String sql = "SELECT tc FROM kullanicilar WHERE id = ?";
        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("tc");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    private void baslatArayuz() {
        setTitle("Yolcu Bilgileri");
        setSize(550, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Üst panel
        JPanel pnlBaslik = new JPanel(new BorderLayout());
        pnlBaslik.setBackground(new Color(54, 69, 79));
        pnlBaslik.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnGeri = new JButton("<< İptal");
        btnGeri.setBackground(Color.RED);
        btnGeri.setForeground(Color.WHITE);
        btnGeri.addActionListener(e -> {
            new SeferListesiEkrani();
            dispose();
        });

        JLabel lblBaslik = new JLabel("YOLCU BİLGİLERİ", SwingConstants.CENTER);
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));

        pnlBaslik.add(btnGeri, BorderLayout.WEST);
        pnlBaslik.add(lblBaslik, BorderLayout.CENTER);

        add(pnlBaslik, BorderLayout.NORTH);

        // Orta panel
        JPanel pnlAnaIcerik = new JPanel();
        pnlAnaIcerik.setLayout(new BoxLayout(pnlAnaIcerik, BoxLayout.Y_AXIS));
        pnlAnaIcerik.setBackground(new Color(240, 248, 255));
        pnlAnaIcerik.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < koltuklar.size(); i++) {
            pnlAnaIcerik.add(yolcuKartiOlustur(koltuklar.get(i), i));
            pnlAnaIcerik.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(pnlAnaIcerik);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Alt panel
        JPanel pnlAlt = new JPanel(new BorderLayout());
        pnlAlt.setBackground(Color.WHITE);
        pnlAlt.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTutar = new JLabel("Toplam: " + toplamTutar + " TL");
        lblTutar.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTutar.setForeground(new Color(0, 100, 0));

        JButton btnTamamla = new JButton("ÖDEMEYİ TAMAMLA >");
        btnTamamla.setBackground(new Color(255, 140, 0));
        btnTamamla.setForeground(Color.WHITE);
        btnTamamla.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnTamamla.addActionListener(e -> islemiTamamla());

        pnlAlt.add(lblTutar, BorderLayout.WEST);
        pnlAlt.add(btnTamamla, BorderLayout.EAST);
        add(pnlAlt, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel yolcuKartiOlustur(int koltukNo, int index) {
        JPanel kart = new JPanel(new GridLayout(2, 2, 10, 10));
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 2),
                " Koltuk No: " + koltukNo + " "
        ));
        kart.setBorder(BorderFactory.createCompoundBorder(kart.getBorder(), new EmptyBorder(10, 10, 10, 10)));
        kart.setMaximumSize(new Dimension(1000, 120));

        JTextField txtAd = new JTextField();
        JTextField txtSoyad = new JTextField();
        JTextField txtTc = new JTextField();

        // --- İLK KOLTUK İÇİN OTOMATİK DOLDURMA ---
        if (index == 0 && ilkAdSoyad != null && !ilkAdSoyad.isEmpty()) {
            String[] isimParcala = ilkAdSoyad.split(" ", 2);
            txtAd.setText(isimParcala[0]);
            if (isimParcala.length > 1) txtSoyad.setText(isimParcala[1]);

            // TC'yi de dolduruyoruz
            txtTc.setText(ilkTc);
        }
        // ------------------------------------------

        txtTc.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) || txtTc.getText().length() >= 11) {
                    e.consume();
                }
            }
        });

        JComboBox<String> cmbCinsiyet = new JComboBox<>(new String[]{"Seçiniz...", "Erkek", "Kadın"});
        cmbCinsiyet.setBackground(Color.WHITE);

        adList.add(txtAd);
        soyadList.add(txtSoyad);
        tcList.add(txtTc);
        cinsiyetList.add(cmbCinsiyet);

        kart.add(panelField("Ad:", txtAd));
        kart.add(panelField("Soyad:", txtSoyad));
        kart.add(panelField("TC No:", txtTc));
        kart.add(panelField("Cinsiyet:", cmbCinsiyet));

        return kart;
    }

    private JPanel panelField(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(5, 0));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(labelText);
        lbl.setPreferredSize(new Dimension(60, 20));
        p.add(lbl, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void islemiTamamla() {
        String seferNoDb = seferBilgisi.split(" \\| ")[0];

        //  Sorguya satin_alan_id eklendi
        String sql = "INSERT INTO biletler (pnr, sefer_no, koltuk_no, yolcu_ad, yolcu_tc, satin_alan_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < koltuklar.size(); i++) {

                if (adList.get(i).getText().isEmpty() ||
                        soyadList.get(i).getText().isEmpty() ||
                        tcList.get(i).getText().isEmpty() ||
                        cinsiyetList.get(i).getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Lütfen tüm bilgileri doldurunuz ve Cinsiyet seçiniz!");
                    return;
                }

                if (tcList.get(i).getText().length() != 11) {
                    JOptionPane.showMessageDialog(this, "TC 11 hane olmalı!");
                    return;
                }

                String adSoyad = adList.get(i).getText() + " " + soyadList.get(i).getText();
                String tc = tcList.get(i).getText();
                String koltukNo = String.valueOf(koltuklar.get(i));

                Bilet yeniBilet = new Bilet(seferBilgisi, koltukNo, adSoyad, tc);

                // Listeye ekle Anlık görünüm için
                AnaMenu.alinanBiletler.add(yeniBilet);

                // Veritabanı parametreleri
                pstmt.setString(1, yeniBilet.getPnr());
                pstmt.setString(2, seferNoDb);
                pstmt.setString(3, koltukNo);
                pstmt.setString(4, adSoyad);
                pstmt.setString(5, tc);
                pstmt.setInt(6, AnaMenu.aktifKullaniciId); //---->  kullanıcının ID'sini kaydediyoruz (6. soru işareti)
                

                pstmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Satış Başarılı!\nBiletleriniz veritabanına kaydedildi.\nİyi Yolculuklar.");

            new AnaMenu();
            dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Veritabanı Kayıt Hatası: " + e.getMessage());
        }
    }
}