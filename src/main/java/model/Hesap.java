package model;

import exception.BankaException;
import exception.GecersizTutarException;
import exception.HesapDondurulmusException;
import exception.YetersizBakiyeException;
import strategy.FaizStratejisi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Hesap {
    private final String hesapNo;
    private final Musteri sahip;
    private double bakiye;
    private boolean dondurulmus;
    private final FaizStratejisi faizStratejisi;
    private final List<Islem> islemGecmisi;

    protected Hesap(String hesapNo, Musteri sahip, double baslangicBakiye, FaizStratejisi faizStratejisi) {
        if (baslangicBakiye < 0) {
            throw new GecersizTutarException("Başlangıç bakiyesi negatif olamaz.");
        }
        this.hesapNo = hesapNo;
        this.sahip = sahip;
        this.bakiye = baslangicBakiye;
        this.dondurulmus = false;
        this.faizStratejisi = faizStratejisi;
        this.islemGecmisi = new ArrayList<>();
    }

    protected void aktiflikKontrolEt() {
        if (dondurulmus) {
            throw new HesapDondurulmusException("Hesap dondurulmuş durumda, işlem yapılamaz: " + hesapNo);
        }
    }

    protected void tutarPozitifMi(double tutar) {
        if (tutar <= 0) {
            throw new GecersizTutarException("İşlem tutarı sıfırdan büyük olmalıdır.");
        }
    }

    protected void tarihGecerliMi(LocalDate tarih) {
        if (tarih == null) {
            throw new BankaException("İşlem tarihi boş (null) olamaz.");
        }
    }

    public void paraYatir(double tutar, LocalDate tarih) {
        aktiflikKontrolEt();
        tutarPozitifMi(tutar);
        tarihGecerliMi(tarih);
        bakiye += tutar;
        islemEkle(new Islem(IslemTuru.PARA_YATIRMA, tutar, tarih, "Para yatırma işlemi"));
    }

    public void paraCek(double tutar, LocalDate tarih) {
        aktiflikKontrolEt();
        tutarPozitifMi(tutar);
        tarihGecerliMi(tarih);
        cekimKuraliKontrolEt(tutar);
        if (bakiye < tutar) {
            throw new YetersizBakiyeException("Yetersiz bakiye. Mevcut bakiye: " + bakiye);
        }
        bakiye -= tutar;
        islemEkle(new Islem(IslemTuru.PARA_CEKME, tutar, tarih, "Para çekme işlemi"));
    }

    public void transferGonder(double tutar, LocalDate tarih, String aliciHesapNo) {
        aktiflikKontrolEt();
        tutarPozitifMi(tutar);
        tarihGecerliMi(tarih);
        cekimKuraliKontrolEt(tutar);
        if (bakiye < tutar) {
            throw new YetersizBakiyeException("Transfer için yetersiz bakiye. Mevcut bakiye: " + bakiye);
        }
        bakiye -= tutar;
        islemEkle(new Islem(IslemTuru.TRANSFER_GIDEN, tutar, tarih, aliciHesapNo + " hesabına transfer"));
    }

    public void transferAl(double tutar, LocalDate tarih, String gonderenHesapNo) {
        aktiflikKontrolEt();
        tutarPozitifMi(tutar);
        tarihGecerliMi(tarih);
        bakiye += tutar;
        islemEkle(new Islem(IslemTuru.TRANSFER_GELEN, tutar, tarih, gonderenHesapNo + " hesabından transfer"));
    }

    protected abstract void cekimKuraliKontrolEt(double tutar);

    public void aylikFaizUygula(LocalDate tarih) {
        aktiflikKontrolEt();
        tarihGecerliMi(tarih);
        double faizTutari = faizStratejisi.faizHesapla(bakiye);
        if (faizTutari > 0) {
            bakiye += faizTutari;
            islemEkle(new Islem(IslemTuru.FAIZ_UYGULAMA, faizTutari, tarih, "Aylık faiz getirisi"));
        }
    }

    public void dondur() {
        this.dondurulmus = true;
    }

    public void aktiflestir() {
        this.dondurulmus = false;
    }

    public void islemEkle(Islem islem) {
        islemGecmisi.add(islem);
    }

    public String getHesapNo() {
        return hesapNo;
    }

    public Musteri getSahip() {
        return sahip;
    }

    public double getBakiye() {
        return bakiye;
    }

    public boolean isDondurulmus() {
        return dondurulmus;
    }

    public List<Islem> getIslemGecmisi() {
        return Collections.unmodifiableList(islemGecmisi);
    }
}