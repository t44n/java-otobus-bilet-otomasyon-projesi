package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KoltukSecimEkrani extends JFrame {

    private Sefer secilenSefer;
    private ArrayList<Integer> secilenKoltuklar = new ArrayList<>();
    private List<Integer> veritabanindakiDoluKoltuklar;

    private JLabel lblToplamTutar;
    private JLabel lblSecilenler;

    public KoltukSecimEkrani(Sefer sefer) {
        this.secilenSefer = sefer;
        this.veritabanindakiDoluKoltuklar = doluKoltuklariGetir();

        setTitle("Koltuk Seçimi - " + sefer.getSeferNo());
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- SOL PANEL (OTOBÜS DÜZENİ) ---
        boolean is2arti1 = sefer.getTip().contains("2+1");
        int sutunSayisi = is2arti1 ? 3 : 4;
        int toplamKoltuk = is2arti1 ? 30 : 44;
        int koltukGenislik = is2arti1 ? 70 : 55;

        JPanel pnlOtobus = new JPanel(null);
        pnlOtobus.setPreferredSize(new Dimension(650, 900));
        pnlOtobus.setBackground(new Color(230, 230, 230));
        pnlOtobus.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
                "Otobüs Düzeni: " + sefer.getTip()));

        // Kaptan
        JLabel lblSofor = new JLabel("KAPTAN", SwingConstants.CENTER);
        lblSofor.setOpaque(true);
        lblSofor.setBackground(Color.BLACK);
        lblSofor.setForeground(Color.WHITE);
        lblSofor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSofor.setBounds(30, 30, 80, 40);
        pnlOtobus.add(lblSofor);

        // Koltuklar
        int xStart = 50, yStart = 100, h = 50, gap = 15;
        int koridor = is2arti1 ? 100 : 70;

        for (int i = 1; i <= toplamKoltuk; i++) {
            JButton btn = new JButton(String.valueOf(i));
            btn.setMargin(new Insets(0,0,0,0));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

            int row = (i - 1) / sutunSayisi;
            int col = (i - 1) % sutunSayisi;
            int x = xStart + (col * (koltukGenislik + gap));
            if (col >= 2) x += koridor;
            int y = yStart + (row * (h + gap));
            btn.setBounds(x, y, koltukGenislik, h);

            if (veritabanindakiDoluKoltuklar.contains(i)) {
                btn.setBackground(Color.RED);
                btn.setForeground(Color.WHITE);
                btn.setEnabled(false);
                btn.setText("DOLU");
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLACK);
            }

            int no = i;
            btn.addActionListener(e -> koltukSec(btn, no));
            pnlOtobus.add(btn);
        }

        JScrollPane scroll = new JScrollPane(pnlOtobus);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);

        // --- SAĞ PANEL (DETAYLAR) ---
        JPanel pnlSag = new JPanel();
        pnlSag.setPreferredSize(new Dimension(380, 0));
        pnlSag.setLayout(new BoxLayout(pnlSag, BoxLayout.Y_AXIS));
        pnlSag.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnlSag.setBackground(Color.WHITE);

        JButton btnGeri = new JButton("<< Listeye Dön");
        btnGeri.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGeri.addActionListener(e -> {
            new SeferListesiEkrani();
            dispose();
        });
        pnlSag.add(btnGeri);
        pnlSag.add(Box.createVerticalStrut(20));

        JLabel lblBaslik = new JLabel("SEFER BİLGİLERİ");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(new Color(0, 51, 102));
        pnlSag.add(lblBaslik);
        pnlSag.add(Box.createVerticalStrut(10));

        // Sefer Bilgi Listesi (Tasarım açısından temiz olması için ve az birşeyde HTML kullanmamızı istediğiniz için bu şekilde yaptık)
        String detayHtml = "<html>" +
                "<style>p {margin-bottom: 8px; font-family: Segoe UI; font-size: 13px;}</style>" +
                "<p><b>Sefer No:</b> " + sefer.getSeferNo() + "</p>" +
                "<p><b>Güzergah:</b> <span style='color:blue'>" + sefer.getKalkis() + " > " + sefer.getVaris() + "</span></p>" +
                "<p><b>Tarih:</b> " + sefer.getTarih() + "</p>" +
                "<p><b>Saat:</b> " + sefer.getSaat() + "</p>" +
                "<p><b>Otobüs:</b> " + sefer.getMarka() + " (" + sefer.getTip() + ")</p>" +
                "<p><b>Plaka:</b> " + sefer.getPlaka() + "</p>" +
                "<p><b>Mesafe:</b> " + sefer.getMesafe() + " KM</p>" +
                "<p><b>Bilet Fiyatı:</b> <span style='color:green; font-weight:bold'>" + sefer.getFiyat() + " TL</span></p>" +
                "</html>";

        JLabel lblDetaylar = new JLabel(detayHtml);
        pnlSag.add(lblDetaylar);

        pnlSag.add(Box.createVerticalStrut(15));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(1000, 5));
        pnlSag.add(sep);
        pnlSag.add(Box.createVerticalStrut(15));

        JLabel lblSecimBaslik = new JLabel("SEÇİLEN KOLTUKLAR");
        lblSecimBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlSag.add(lblSecimBaslik);

        lblSecilenler = new JLabel("Henüz seçim yapılmadı");
        lblSecilenler.setForeground(Color.RED);
        lblSecilenler.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlSag.add(lblSecilenler);

        pnlSag.add(Box.createVerticalStrut(20));

        JLabel lblTutarBaslik = new JLabel("TOPLAM TUTAR");
        lblTutarBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlSag.add(lblTutarBaslik);

        lblToplamTutar = new JLabel("0 TL");
        lblToplamTutar.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblToplamTutar.setForeground(new Color(0, 153, 51));
        pnlSag.add(lblToplamTutar);

        pnlSag.add(Box.createVerticalGlue());

        // --- DEVAM ET BUTONU ---
        JButton btnDevam = new JButton("DEVAM ET >");
        btnDevam.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnDevam.setBackground(new Color(0, 102, 204));
        btnDevam.setForeground(Color.WHITE);
        btnDevam.setMaximumSize(new Dimension(1000, 50));

        btnDevam.addActionListener(e -> {
            if (secilenKoltuklar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen koltuk seçiniz.");
                return;
            }

            // GİRİŞ KONTROLÜ
            if (!AnaMenu.girisYapildi) {
                int secim = JOptionPane.showConfirmDialog(this,
                        "İşleme devam etmek için giriş yapmalısınız.\nGiriş sayfasına yönlendirilmek ister misiniz?",
                        "Giriş Gerekli",
                        JOptionPane.YES_NO_OPTION);

                if (secim == JOptionPane.YES_OPTION) {
                    new GirisEkrani();
                    dispose(); // Ekranı Kapatır
                }
                return;
            }

            int toplamTutar = (int) (secilenKoltuklar.size() * sefer.getFiyat());
            String ozet = sefer.getSeferNo() + " | " + sefer.getKalkis() + " > " + sefer.getVaris();
            new YolcuBilgileriEkrani(secilenKoltuklar, ozet, toplamTutar);
            dispose();
        });

        pnlSag.add(btnDevam);
        add(pnlSag, BorderLayout.EAST);

        setVisible(true);
    }

    private List<Integer> doluKoltuklariGetir() {
        List<Integer> doluList = new ArrayList<>();
        String sql = "SELECT koltuk_no FROM biletler WHERE sefer_no = ? AND durum = 'AKTİF'";
        try (Connection conn = DB.baglan(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, secilenSefer.getSeferNo());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                try { doluList.add(Integer.parseInt(rs.getString("koltuk_no"))); } catch (Exception e) {}
            }
        } catch (SQLException e) {}
        return doluList;
    }

    private void koltukSec(JButton btn, int no) {
        if (secilenKoltuklar.contains(no)) {
            secilenKoltuklar.remove(Integer.valueOf(no));
            btn.setBackground(Color.WHITE);
        } else {
            if (secilenKoltuklar.size() >= 5) {
                JOptionPane.showMessageDialog(this, "Aynı anda en fazla 5 koltuk alabilirsiniz!");
                return;
            }
            secilenKoltuklar.add(no);
            btn.setBackground(new Color(50, 205, 50));
        }

        if(secilenKoltuklar.isEmpty()) {
            lblSecilenler.setText("Henüz seçim yapılmadı");
            lblSecilenler.setForeground(Color.RED);
        } else {
            lblSecilenler.setText(secilenKoltuklar.toString());
            lblSecilenler.setForeground(Color.BLACK);
        }

        lblToplamTutar.setText((int)(secilenKoltuklar.size() * secilenSefer.getFiyat()) + " TL");
    }
}