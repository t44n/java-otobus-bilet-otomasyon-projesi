package OtobusOtomasyon;

public class Sefer {
    private int id;
    private String seferNo;
    private String kalkis;
    private String varis;
    private String tarih;
    private String saat;
    private double fiyat;
    private int mesafe;
    private String plaka;
    private String marka;
    private String tip; // "2+1" veya "2+2"

    // Constructor (Veritabanından gelen veriyi nesneye çevirmek için)
    public Sefer(int id, String seferNo, String kalkis, String varis, String tarih, String saat, double fiyat, int mesafe, String plaka, String marka, String tip) {
        this.id = id;
        this.seferNo = seferNo;
        this.kalkis = kalkis;
        this.varis = varis;
        this.tarih = tarih;
        this.saat = saat;
        this.fiyat = fiyat;
        this.mesafe = mesafe;
        this.plaka = plaka;
        this.marka = marka;
        this.tip = tip;
    }

    // Getter Metotları (Verileri okumak için)
    public int getId() { return id; }
    public String getSeferNo() { return seferNo; }
    public String getKalkis() { return kalkis; }
    public String getVaris() { return varis; }
    public String getTarih() { return tarih; }
    public String getSaat() { return saat; }
    public double getFiyat() { return fiyat; }
    public int getMesafe() { return mesafe; }
    public String getPlaka() { return plaka; }
    public String getMarka() { return marka; }
    public String getTip() { return tip; }

    // Listelerde içeriği görmek için toString metodu
    @Override
    public String toString() {
        return seferNo + " | " + kalkis + " > " + varis + " (" + tarih + " - " + saat + ")";
    }
}