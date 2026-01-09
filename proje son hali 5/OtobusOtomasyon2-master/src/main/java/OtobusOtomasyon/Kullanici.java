package OtobusOtomasyon;

public class Kullanici {
    private int id;
    private String ad;
    private String soyad;
    private String email;
    private String tc;
    private String sifre;
    private String rol; // "admin" veya "user"

    public Kullanici(int id, String ad, String soyad, String email, String tc, String sifre, String rol) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.tc = tc;
        this.sifre = sifre;
        this.rol = rol;
    }

    // Getter Metotları
    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getEmail() { return email; }
    public String getTc() { return tc; }
    public String getSifre() { return sifre; }
    public String getRol() { return rol; }
}