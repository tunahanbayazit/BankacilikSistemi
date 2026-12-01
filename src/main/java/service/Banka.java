package service;

import exception.BankaException;
import exception.GecersizTutarException;
import exception.HesapBulunamadiException;
import exception.HesapDondurulmusException;
import factory.HesapFabrikasi;
import model.Hesap;
import model.HesapTuru;
import model.Islem;
import model.Musteri;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Banka {
    private final Map<String, Hesap> hesaplar = new HashMap<>();
    private final HesapFabrikasi hesapFabrikasi;

    public Banka() {
        this.hesapFabrikasi = new HesapFabrikasi();
    }

    public Hesap hesapAc(HesapTuru tur, String hesapNo, Musteri musteri, double baslangicBakiye) {
        if (hesapNo == null || hesapNo.isBlank()) {
            throw new BankaException("Hesap numarası boş olamaz.");
        }
        if (musteri == null) {
            throw new BankaException("Müşteri bilgisi boş olamaz.");
        }
        if (hesaplar.containsKey(hesapNo)) {
            throw new BankaException("Bu hesap numarası zaten mevcut: " + hesapNo);
        }
        Hesap yeniHesap = hesapFabrikasi.hesapOlustur(tur, hesapNo, musteri, baslangicBakiye);
        hesaplar.put(hesapNo, yeniHesap);
        return yeniHesap;
    }

    public Hesap hesapGetir(String hesapNo) {
        if (hesapNo == null || hesapNo.isBlank()) {
            throw new HesapBulunamadiException("Geçersiz hesap numarası.");
        }
        Hesap hesap = hesaplar.get(hesapNo);
        if (hesap == null) {
            throw new HesapBulunamadiException("Hesap bulunamadı: " + hesapNo);
        }
        return hesap;
    }

    public void paraYatir(String hesapNo, double tutar, LocalDate tarih) {
        Hesap hesap = hesapGetir(hesapNo);
        hesap.paraYatir(tutar, tarih);
    }

    public void paraCek(String hesapNo, double tutar, LocalDate tarih) {
        Hesap hesap = hesapGetir(hesapNo);
        hesap.paraCek(tutar, tarih);
    }

    public void transferYap(String gonderenHesapNo, String aliciHesapNo, double tutar, LocalDate tarih) {
        if (gonderenHesapNo == null || aliciHesapNo == null) {
            throw new HesapBulunamadiException("Gönderen veya alıcı hesap numarası boş olamaz.");
        }
        if (gonderenHesapNo.equals(aliciHesapNo)) {
            throw new BankaException("Aynı hesaba transfer yapılamaz.");
        }
        if (tutar <= 0) {
            throw new GecersizTutarException("Transfer tutarı sıfırdan büyük olmalıdır.");
        }

        Hesap gonderen = hesapGetir(gonderenHesapNo);
        Hesap alici = hesapGetir(aliciHesapNo);

        if (gonderen.isDondurulmus() || alici.isDondurulmus()) {
            throw new HesapDondurulmusException("Transfer işlemindeki hesaplardan biri dondurulmuş.");
        }

        // Önce gönderenden düşülür (bakiye veya limit hatası varsa alıcıya para geçmez)
        gonderen.transferGonder(tutar, tarih, aliciHesapNo);
        alici.transferAl(tutar, tarih, gonderenHesapNo);
    }

    public List<Islem> islemGecmisiniGetir(String hesapNo) {
        return hesapGetir(hesapNo).getIslemGecmisi();
    }

    public void aylikFaizUygula(String hesapNo, LocalDate tarih) {
        Hesap hesap = hesapGetir(hesapNo);
        hesap.aylikFaizUygula(tarih);
    }

    public void hesabiDondur(String hesapNo) {
        Hesap hesap = hesapGetir(hesapNo);
        hesap.dondur();
    }

    public void hesabiAktiflestir(String hesapNo) {
        Hesap hesap = hesapGetir(hesapNo);
        hesap.aktiflestir();
    }
}