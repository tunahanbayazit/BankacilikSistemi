package model;

import exception.BankaException;

public class Musteri {
    private final String musteriNo;
    private final String adSoyad;

    public Musteri(String musteriNo, String adSoyad) {
        if (musteriNo == null || musteriNo.isBlank()) {
            throw new BankaException("Müşteri numarası boş olamaz.");
        }
        if (adSoyad == null || adSoyad.isBlank()) {
            throw new BankaException("Müşteri adı soyadı boş olamaz.");
        }
        this.musteriNo = musteriNo;
        this.adSoyad = adSoyad;
    }

    public String getMusteriNo() {
        return musteriNo;
    }

    public String getAdSoyad() {
        return adSoyad;
    }
}