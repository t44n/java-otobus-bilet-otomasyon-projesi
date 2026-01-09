package OtobusOtomasyon;

import javax.swing.*;
import java.awt.*;

public class adminGiris extends JFrame {

    private JTextField txtKullanici;
    private JPasswordField txtSifre;

    public adminGiris() {
        setTitle("Yönetici Girişi");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblKullanici = new JLabel("Kullanıcı Adı:");
        lblKullanici.setBounds(30, 30, 100, 20);
        add(lblKullanici);


        txtKullanici = new JTextField();
        txtKullanici.setBounds(130, 30, 120, 20);
        add(txtKullanici);

        JLabel lblSifre = new JLabel("Şifre:");
        lblSifre.setBounds(30, 60, 100, 20);
        add(lblSifre);


        txtSifre = new JPasswordField();
        txtSifre.setBounds(130, 60, 120, 20);
        add(txtSifre);

        JButton btnGiris = new JButton("Giriş");
        btnGiris.setBounds(100, 100, 80, 30);
        add(btnGiris);

        btnGiris.addActionListener(e -> {
            String kadi = txtKullanici.getText();
            String sifre = new String(txtSifre.getPassword());

            // --- DEĞİŞİKLİK 3: Kullanıcı adı 'tan' ve şifre '1234' yapıldı ---
            if (kadi.equals("tan") && sifre.equals("1234")) {
                JOptionPane.showMessageDialog(this, "Giriş Başarılı!");

                // Ana Menüyü kapat
                for (Window window : Window.getWindows()) {
                    if (window instanceof AnaMenu) {
                        window.dispose();
                    }
                }

                new adminYetkiliPanel(); // Yetkili Paneline Git
                dispose(); // Giriş ekranını kapat
            } else {
                JOptionPane.showMessageDialog(this, "Hatalı Kullanıcı Adı veya Şifre!");
            }
        });

        setVisible(true);
    }
}