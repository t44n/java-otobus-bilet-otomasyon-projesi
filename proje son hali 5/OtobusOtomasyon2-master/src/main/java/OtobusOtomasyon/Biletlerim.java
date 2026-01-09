package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Biletlerim extends JFrame {

    private JPanel pnlListe;

    public Biletlerim() {
        setTitle("Biletlerim ve İade İşlemleri");
        setSize(550, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- ÜST BAŞLIK ---
        JPanel pnlBaslik = new JPanel(new BorderLayout());
        pnlBaslik.setBackground(new Color(54, 69, 79));
        pnlBaslik.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblBaslik = new JLabel("SATIN ALINAN BİLETLER", SwingConstants.CENTER);
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        pnlBaslik.add(lblBaslik, BorderLayout.CENTER);
        add(pnlBaslik, BorderLayout.NORTH);

        // --- ORTA ALAN (LİSTE) ---
        pnlListe = new JPanel();
        pnlListe.setLayout(new BoxLayout(pnlListe, BoxLayout.Y_AXIS));
        pnlListe.setBackground(new Color(245, 245, 245));
        pnlListe.setBorder(new EmptyBorder(10, 10, 10, 10));

        listeyiDoldur(); // Veritabanından çeker

        JScrollPane scroll = new JScrollPane(pnlListe);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // --- ALT PANEL ---
        JPanel pnlAlt = new JPanel();
        pnlAlt.setBackground(Color.WHITE);
        JButton btnKapat = new JButton("Kapat");
        btnKapat.addActionListener(e -> dispose());
        pnlAlt.add(btnKapat);
        add(pnlAlt, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void listeyiDoldur() {
        pnlListe.removeAll();

        // TC yerine, giriş yapan ID kontrolü yapıyoruz.
        if (AnaMenu.aktifKullaniciId == 0) {
            lblBosMesaj("Kullanıcı girişi yapılmamış.");
            return;
        }

        // --- SQL SORGUSU ---
        String sql = "SELECT * FROM biletler WHERE satin_alan_id = ? ORDER BY id DESC";

        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Giriş yapan kullanıcının ID'sini sorguya veriyoruz
            pstmt.setInt(1, AnaMenu.aktifKullaniciId);

            ResultSet rs = pstmt.executeQuery();
            boolean kayitVar = false;

            while (rs.next()) {
                kayitVar = true;

                String seferNo = rs.getString("sefer_no");
                String koltuk = rs.getString("koltuk_no");
                String yolcu = rs.getString("yolcu_ad");
                String tc = rs.getString("yolcu_tc");
                String durum = rs.getString("durum");
                String pnr = rs.getString("pnr");

                Bilet bilet = new Bilet(seferNo, koltuk, yolcu, tc);

                pnlListe.add(biletKartiOlustur(bilet, pnr, durum));
                pnlListe.add(Box.createVerticalStrut(10));
            }

            if (!kayitVar) {
                lblBosMesaj("Henüz satın alınmış biletiniz yok.");
            }

        } catch (SQLException e) {
            lblBosMesaj("Veri hatası: " + e.getMessage());
        }

        pnlListe.revalidate();
        pnlListe.repaint();
    }

    // ID'den TC bulma
    private String tcGetir(int id) {
        String sql = "SELECT tc FROM kullanicilar WHERE id = ?";
        try (Connection conn = DB.baglan(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()) return rs.getString("tc");
        } catch (SQLException e) {}
        return "";
    }

    private void lblBosMesaj(String mesaj) {
        JLabel lbl = new JLabel(mesaj);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setBorder(new EmptyBorder(20, 0, 0, 0));
        pnlListe.add(lbl);
        pnlListe.repaint();
        pnlListe.revalidate();
    }

    private JPanel biletKartiOlustur(Bilet bilet, String pnr, String durum) {
        JPanel kart = new JPanel(new BorderLayout());
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(10, 15, 10, 15)
        ));
        kart.setMaximumSize(new Dimension(1000, 100));

        boolean iptalEdilmis = "İPTAL EDİLDİ".equals(durum);
        String durumRengi = iptalEdilmis ? "red" : "green";

        // HTML ile tasarımı iyileştirdik
        String htmlBilgi = "<html>" +
                "<span style='color:#666; font-size:10px'>PNR: " + pnr + "</span><br>" +
                "<b style='color:#2F4F4F; font-size:12px'>" + bilet.getSeferDetay() + "</b><br>" +
                "Koltuk: <b>" + bilet.getKoltukNo() + "</b> | " +
                "Yolcu: " + bilet.getYolcuAd() + "<br>" +
                "Durum: <b style='color:" + durumRengi + "'>" + durum + "</b>" +
                "</html>";

        JLabel lblBilgi = new JLabel(htmlBilgi);
        lblBilgi.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnIptal = new JButton(iptalEdilmis ? "İPTAL EDİLDİ" : "İPTAL ET");
        if (iptalEdilmis) {
            btnIptal.setBackground(Color.LIGHT_GRAY);
            btnIptal.setForeground(Color.DARK_GRAY);
            btnIptal.setEnabled(false);
        } else {
            btnIptal.setBackground(new Color(220, 20, 60));
            btnIptal.setForeground(Color.WHITE);
        }

        btnIptal.addActionListener(e -> {
            int onay = JOptionPane.showConfirmDialog(this,
                    "PNR: " + pnr + "\nBu bileti iptal etmek istediğinize emin misiniz?",
                    "Bilet İptali", JOptionPane.YES_NO_OPTION);

            if (onay == JOptionPane.YES_OPTION) {
                // Veritabanında güncelleme işlemi burada gerçekleşiyor (UPDATE)
                iptalEtVeritabani(pnr);
                listeyiDoldur(); // Listeyi yeniler
            }
        });

        kart.add(lblBilgi, BorderLayout.CENTER);
        kart.add(btnIptal, BorderLayout.EAST);

        return kart;
    }

    private void iptalEtVeritabani(String pnr) {
        String sql = "UPDATE biletler SET durum = 'İPTAL EDİLDİ' WHERE pnr = ?";
        try (Connection conn = DB.baglan();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pnr);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Bilet iptal edildi.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }
}