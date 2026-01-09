package OtobusOtomasyon;

import java.util.Random;

public class Bilet  {
    private String pnr;
    private String seferDetay;
    private String koltukNo;
    private String yolcuAd;
    private String yolcuTC;
    private String durum; // "AKTİF" veya "İPTAL EDİLDİ"

    public Bilet(String seferDetay, String koltukNo, String yolcuAd, String yolcuTC) {
        this.seferDetay = seferDetay;
        this.koltukNo = koltukNo;
        this.yolcuAd = yolcuAd;
        this.yolcuTC = yolcuTC;
        this.durum = "AKTİF";
        this.pnr = pnrUret();
    }

    private String pnrUret() {
        String alfabe = "ABCDEF0123456789";
        StringBuilder sb = new StringBuilder("PNR-");
        Random rnd = new Random();
        for(int i=0; i<4; i++) sb.append(alfabe.charAt(rnd.nextInt(alfabe.length())));
        return sb.toString();
    }

    public void iptalEt() {
        this.durum = "İPTAL EDİLDİ";
    }

    // Getterlar
    public String getPnr() { return pnr; }
    public String getSeferDetay() { return seferDetay; }
    public String getKoltukNo() { return koltukNo; }
    public String getYolcuAd() { return yolcuAd; }
    public String getYolcuTC() { return yolcuTC; }
    public String getDurum() { return durum; }
}