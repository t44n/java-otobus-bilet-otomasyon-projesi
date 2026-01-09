package OtobusOtomasyon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.Random;

public class adminSefer extends JFrame {

    private JComboBox<String> cmbKalkis, cmbVaris, cmbMarka, cmbTip;
    private JTextField txtTarih, txtSaat, txtFiyat, txtMesafe, txtPlaka;
    private JTable table;
    private DefaultTableModel model;

    // Hangi satırı düzenlediğimizi bilmek için ID tutuyoruz ,-1 ise seçim yok demektir
    private int seciliId = -1;

    public adminSefer() {
        setTitle("Admin - Sefer Yönetimi (Ekle / Sil / Güncelle)");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- SOL PANEL (FORM ALANI) ---
        JPanel pnlForm = new JPanel(new GridLayout(12, 2, 10, 10)); // Satır sayısı arttı
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Sefer İşlemleri"),
                new EmptyBorder(10, 10, 10, 10)
        ));
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setPreferredSize(new Dimension(340, 0));

        // Şehirler ve Markalar
        String[] sehirler = {"İstanbul", "Ankara", "İzmir", "Antalya", "Bursa", "Trabzon", "Adana", "Konya", "Eskişehir"};
        String[] markalar = {"Mercedes Travego", "Neoplan Tourliner", "MAN Lion's Coach", "Temsa Safir", "Setra"};

        pnlForm.add(new JLabel("Kalkış Yeri:"));
        cmbKalkis = new JComboBox<>(sehirler); pnlForm.add(cmbKalkis);

        pnlForm.add(new JLabel("Varış Yeri:"));
        cmbVaris = new JComboBox<>(sehirler); pnlForm.add(cmbVaris);

        pnlForm.add(new JLabel("Tarih (GG.AA.YYYY):"));
        txtTarih = new JTextField(); pnlForm.add(txtTarih);

        pnlForm.add(new JLabel("Saat (SS:DK):"));
        txtSaat = new JTextField(); pnlForm.add(txtSaat);

        pnlForm.add(new JLabel("Bilet Fiyatı (TL):"));
        txtFiyat = new JTextField(); pnlForm.add(txtFiyat);

        pnlForm.add(new JLabel("Mesafe (KM):"));
        txtMesafe = new JTextField(); pnlForm.add(txtMesafe);

        pnlForm.add(new JLabel("Otobüs Plaka:"));
        txtPlaka = new JTextField(); pnlForm.add(txtPlaka);

        pnlForm.add(new JLabel("Marka:"));
        cmbMarka = new JComboBox<>(markalar); pnlForm.add(cmbMarka);

        pnlForm.add(new JLabel("Koltuk Tipi:"));
        cmbTip = new JComboBox<>(new String[]{"2+1", "2+2"});
        pnlForm.add(cmbTip);

        // --- BUTON GRUBU (Ekle, Güncelle, Sil) ---

        JButton btnEkle = new JButton("EKLE");
        btnEkle.setBackground(new Color(46, 139, 87));
        btnEkle.setForeground(Color.WHITE);
        pnlForm.add(btnEkle);

        JButton btnGuncelle = new JButton("GÜNCELLE");
        btnGuncelle.setBackground(new Color(30, 144, 255));
        btnGuncelle.setForeground(Color.WHITE);
        pnlForm.add(btnGuncelle);

        JButton btnSil = new JButton("SİL");
        btnSil.setBackground(new Color(178, 34, 34));
        btnSil.setForeground(Color.WHITE);
        pnlForm.add(btnSil);

        JButton btnTemizle = new JButton("Seçimi Temizle");
        pnlForm.add(btnTemizle);

        // Geri Dön Butonu
        JButton btnGeri = new JButton("<< GERİ DÖN");
        btnGeri.setBackground(Color.GRAY);
        btnGeri.setForeground(Color.WHITE);
        btnGeri.addActionListener(e -> dispose());
        // Layout düzeni için boş label ve buton
        pnlForm.add(new JLabel(""));
        pnlForm.add(btnGeri);

        add(pnlForm, BorderLayout.WEST);

        // --- ORTA PANEL (TABLO) ---
        model = new DefaultTableModel();

        model.setColumnIdentifiers(new String[]{"ID", "Sefer No", "Kalkış", "Varış", "Tarih", "Saat", "Fiyat", "Plaka", "Tip", "Marka", "Mesafe"});

        table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tablo üzerinde elle düzenlemeye izin verilmiyor!!
            }
        };
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // --- OLAYLAR (EVENTS) ---

        // 1. Tabloya Tıklama Olayı (Verileri Doldur)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tablodanVeriCek();
            }
        });

        btnEkle.addActionListener(e -> veritabaninaEkle());
        btnGuncelle.addActionListener(e -> veritabaniGuncelle());
        btnSil.addActionListener(e -> veritabaniSil());
        btnTemizle.addActionListener(e -> formTemizle());

        verileriGetir(); // Başlangıçta listele
        setVisible(true);
    }

    // --- TABLODAN SEÇİLENİ FORM KUTULARINA DOLDURMA ---
    private void tablodanVeriCek() {
        int row = table.getSelectedRow();
        if (row != -1) {
            // Tablodaki verileri alıyoruz
            seciliId = (int) model.getValueAt(row, 0); // ID yi hafızaya aldık

            // Diğer verileri kutulara yerleştir
            cmbKalkis.setSelectedItem(model.getValueAt(row, 2).toString());
            cmbVaris.setSelectedItem(model.getValueAt(row, 3).toString());
            txtTarih.setText(model.getValueAt(row, 4).toString());
            txtSaat.setText(model.getValueAt(row, 5).toString());
            txtFiyat.setText(model.getValueAt(row, 6).toString());
            txtPlaka.setText(model.getValueAt(row, 7).toString());
            cmbTip.setSelectedItem(model.getValueAt(row, 8).toString());
            cmbMarka.setSelectedItem(model.getValueAt(row, 9).toString());
            txtMesafe.setText(model.getValueAt(row, 10).toString());
        }
    }

    // --- EKLEME ---
    private void veritabaninaEkle() {
        if(seciliId != -1) {
            JOptionPane.showMessageDialog(this, "Şu an bir kayıt seçili. Yeni ekleme yapmak için önce 'Seçimi Temizle' butonuna basınız.");
            return;
        }

        try {
            String kalkis = (String) cmbKalkis.getSelectedItem();
            String varis = (String) cmbVaris.getSelectedItem();
            String tarih = txtTarih.getText();
            String saat = txtSaat.getText();
            String plaka = txtPlaka.getText();
            String marka = (String) cmbMarka.getSelectedItem();
            String tip = (String) cmbTip.getSelectedItem();

            if(kalkis.equals(varis)) {
                JOptionPane.showMessageDialog(this, "Kalkış ve Varış aynı olamaz!");
                return;
            }
            if(txtFiyat.getText().isEmpty() || tarih.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen alanları doldurunuz!");
                return;
            }

            double fiyat = Double.parseDouble(txtFiyat.getText());
            int mesafe = Integer.parseInt(txtMesafe.getText());

            // Otomatik Sefer No
            String seferNo = kalkis.substring(0,2).toUpperCase() + "-" +
                    varis.substring(0,2).toUpperCase() + "-" +
                    (new Random().nextInt(900) + 100);

            String sql = "INSERT INTO seferler (sefer_no, kalkis, varis, tarih, saat, fiyat, mesafe, plaka, marka, tip) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = DB.baglan(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, seferNo);
                pstmt.setString(2, kalkis);
                pstmt.setString(3, varis);
                pstmt.setString(4, tarih);
                pstmt.setString(5, saat);
                pstmt.setDouble(6, fiyat);
                pstmt.setInt(7, mesafe);
                pstmt.setString(8, plaka);
                pstmt.setString(9, marka);
                pstmt.setString(10, tip);

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Eklendi!");
                formTemizle();
                verileriGetir();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    // --- GÜNCELLEME (YENİ) ---
    private void veritabaniGuncelle() {
        if (seciliId == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan güncellenecek bir sefer seçiniz.");
            return;
        }

        try {
            String sql = "UPDATE seferler SET kalkis=?, varis=?, tarih=?, saat=?, fiyat=?, mesafe=?, plaka=?, marka=?, tip=? WHERE id=?";

            try (Connection conn = DB.baglan(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, (String) cmbKalkis.getSelectedItem());
                pstmt.setString(2, (String) cmbVaris.getSelectedItem());
                pstmt.setString(3, txtTarih.getText());
                pstmt.setString(4, txtSaat.getText());
                pstmt.setDouble(5, Double.parseDouble(txtFiyat.getText()));
                pstmt.setInt(6, Integer.parseInt(txtMesafe.getText()));
                pstmt.setString(7, txtPlaka.getText());
                pstmt.setString(8, (String) cmbMarka.getSelectedItem());
                pstmt.setString(9, (String) cmbTip.getSelectedItem());
                pstmt.setInt(10, seciliId); // Seçili ID'ye göre güncelle

                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sefer Güncellendi!");
                formTemizle();
                verileriGetir();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Güncelleme Hatası: " + e.getMessage());
        }
    }

    // --- SİLME (YENİ) ---
    private void veritabaniSil() {
        if (seciliId == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek bir sefer seçiniz.");
            return;
        }

        int onay = JOptionPane.showConfirmDialog(this, "Bu seferi silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM seferler WHERE id=?";
            try (Connection conn = DB.baglan(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, seciliId);
                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Sefer Silindi.");
                formTemizle();
                verileriGetir();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Silme Hatası: " + e.getMessage());
            }
        }
    }

    // --- LİSTELEME ---
    private void verileriGetir() {
        model.setRowCount(0);
        try (Connection conn = DB.baglan();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM seferler ORDER BY id DESC")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("sefer_no"),
                        rs.getString("kalkis"),
                        rs.getString("varis"),
                        rs.getString("tarih"),
                        rs.getString("saat"),
                        rs.getDouble("fiyat"),
                        rs.getString("plaka"),
                        rs.getString("tip"),
                        rs.getString("marka"),
                        rs.getInt("mesafe")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void formTemizle() {
        txtTarih.setText("");
        txtSaat.setText("");
        txtFiyat.setText("");
        txtMesafe.setText("");
        txtPlaka.setText("");
        cmbKalkis.setSelectedIndex(0);
        cmbVaris.setSelectedIndex(0);
        table.clearSelection();
        seciliId = -1; // Seçimi sıfırla
    }
}