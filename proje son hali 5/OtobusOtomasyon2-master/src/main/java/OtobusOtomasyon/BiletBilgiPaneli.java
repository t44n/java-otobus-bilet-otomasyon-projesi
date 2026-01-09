package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*;

public class BiletBilgiPaneli extends JFrame {

    private JTextField txtAdSoyad;
    private JTextField txtTC;
    private JComboBox<String> cmbCinsiyet;
    private JButton btnKaydet;

    public BiletBilgiPaneli(boolean girisYapildi) {
        setTitle("Yolcu Bilgileri");
        setSize(400, 250);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblAdSoyad = new JLabel("Ad Soyad:");
        lblAdSoyad.setBounds(30, 30, 100, 25);
        add(lblAdSoyad);

        txtAdSoyad = new JTextField();
        txtAdSoyad.setBounds(140, 30, 200, 25);
        add(txtAdSoyad);

        JLabel lblTC = new JLabel("TC Kimlik No:");
        lblTC.setBounds(30, 70, 100, 25);
        add(lblTC);

        txtTC = new JTextField();
        txtTC.setBounds(140, 70, 200, 25);
        add(txtTC);

        JLabel lblCinsiyet = new JLabel("Cinsiyet:");
        lblCinsiyet.setBounds(30, 110, 100, 25);
        add(lblCinsiyet);

        cmbCinsiyet = new JComboBox<>(new String[]{"Erkek", "Kadın"});
        cmbCinsiyet.setBounds(140, 110, 200, 25);
        add(cmbCinsiyet);

        // Eğer kullanıcı giriş yapmışsa bilgileri otomatik doldur
        if (girisYapildi) {
            for (String[] u : AnaMenu.kayitliKullanicilar) {
                // u[0] = ad, u[1] = soyad, u[2] = email, u[3] = TC
                if ((u[0] + " " + u[1]).equals(AnaMenu.aktifKullaniciAdi)) {
                    txtAdSoyad.setText(u[0] + " " + u[1]);
                    txtTC.setText(u[3]);
                    break;
                }
            }
        }

        btnKaydet = new JButton("Kaydet");
        btnKaydet.setBounds(140, 160, 100, 30);
        btnKaydet.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Yolcu bilgileri kaydedildi.");
            dispose();
        });
        add(btnKaydet);

        setVisible(true);
    }
}
