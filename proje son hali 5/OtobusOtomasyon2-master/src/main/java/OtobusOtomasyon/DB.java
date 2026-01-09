package OtobusOtomasyon;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DB {

    // Veritabanı dosyamızın adı
    public static final String DB_DOSYASI = "otomasyon.db";
    public static final String URL = "jdbc:sqlite:" + DB_DOSYASI;

    // --- BAĞLANTIYI ALAN METOT ---
    public static Connection baglan() {
        Connection conn = null;
        try {
            // 1. ADIM: Sürücüyü zorla yükle (Hatanın çözümü burası)
            Class.forName("org.sqlite.JDBC");

            // 2. ADIM: Bağlantıyı kur
            conn = DriverManager.getConnection(URL);

        } catch (ClassNotFoundException e) {
            System.out.println("HATA: SQLite Driver bulunamadı! Kütüphaneyi eklediğinden emin ol.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("HATA: Veritabanı bağlantı hatası: " + e.getMessage());
        }
        return conn;
    }

    // --- TABLOLARI OLUŞTURAN METOT ---
    public static void tablolariOlustur() {

        String sqlUsers = "CREATE TABLE IF NOT EXISTS kullanicilar (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ad TEXT," +
                "soyad TEXT," +
                "email TEXT," +
                "tc TEXT UNIQUE," +
                "sifre TEXT," +
                "rol TEXT DEFAULT 'user'" +
                ");";

        String sqlTrips = "CREATE TABLE IF NOT EXISTS seferler (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sefer_no TEXT," +
                "kalkis TEXT," +
                "varis TEXT," +
                "tarih TEXT," +
                "saat TEXT," +
                "fiyat REAL," +
                "mesafe INTEGER," +
                "plaka TEXT," +
                "marka TEXT," +
                "tip TEXT" +
                ");";

        String sqlTickets = "CREATE TABLE IF NOT EXISTS biletler (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "pnr TEXT UNIQUE," +
                "sefer_no TEXT," +
                "koltuk_no TEXT," +
                "yolcu_ad TEXT," +
                "yolcu_tc TEXT," +
                "durum TEXT DEFAULT 'AKTİF'" +
                ");";

        try (Connection conn = baglan();
             Statement stmt = conn.createStatement()) {

            if (conn != null) {
                stmt.execute(sqlUsers);
                stmt.execute(sqlTrips);
                stmt.execute(sqlTickets);
                System.out.println("Veritabanı bağlantısı başarılı! ");
            }

        } catch (SQLException e) {
            // Null pointer almamak için kontrol
            System.out.println("Tablo oluşturma hatası (SQL): " + e.getMessage());
        } catch (NullPointerException e) {
            System.out.println("HATA: Bağlantı NULL döndü. Driver (Kütüphane) tam yüklenmemiş olabilir.");
        }
    }
}