package model;

import java.time.LocalDate;

public class Islem {
    private final IslemTuru tur;
    private final double tutar;
    private final LocalDate tarih;
    private final String aciklama;

    public Islem(IslemTuru tur, double tutar, LocalDate tarih, String aciklama) {
        this.tur = tur;
        this.tutar = tutar;
        this.tarih = tarih;
        this.aciklama = aciklama;
    }

    public IslemTuru getTur() {
        return tur;
    }

    public double getTutar() {
        return tutar;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public String getAciklama() {
        return aciklama;
    }
}