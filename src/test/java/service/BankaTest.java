package service;

import exception.BankaException;
import exception.GecersizTutarException;
import exception.HesapBulunamadiException;
import exception.HesapDondurulmusException;
import exception.YetersizBakiyeException;
import model.Hesap;
import model.HesapTuru;
import model.Islem;
import model.IslemTuru;
import model.Musteri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BankaTest {

    private Banka banka;
    private Musteri musteri1;
    private Musteri musteri2;
    private final LocalDate ornekTarih = LocalDate.of(2026, 12, 3);

    @BeforeEach
    void setUp() {
        banka = new Banka();
        musteri1 = new Musteri("M001", "Tunahan Bayazıt");
        musteri2 = new Musteri("M002", "Ahmet Yılmaz");

        banka.hesapAc(HesapTuru.VADESIZ, "TR100", musteri1, 4000.0);
        banka.hesapAc(HesapTuru.TASARRUF, "TR200", musteri2, 3000.0);
    }

    @Test
    void ayniHesapNumarasiIleTekrarHesapAcilamamali() {
        assertThrows(BankaException.class, () ->
                banka.hesapAc(HesapTuru.VADESIZ, "TR100", musteri1, 1000.0));
    }

    @Test
    void bosHesapNoVeyaNullMusteriIleHesapAcilamamali() {
        assertThrows(BankaException.class, () ->
                banka.hesapAc(HesapTuru.VADESIZ, "", musteri1, 1000.0));
        assertThrows(BankaException.class, () ->
                banka.hesapAc(HesapTuru.VADESIZ, "TR300", null, 1000.0));
    }

    @Test
    void olmayanHesapSorgulandigindaHesapBulunamadiHatasiFirlatmali() {
        assertThrows(HesapBulunamadiException.class, () -> banka.hesapGetir("TR999"));
        assertThrows(HesapBulunamadiException.class, () -> banka.hesapGetir(""));
    }

    @Test
    void bankaUzerindenParaYatirmaVeCekmeCalismali() {
        banka.paraYatir("TR100", 1000.0, ornekTarih);
        banka.paraCek("TR100", 500.0, ornekTarih);

        Hesap hesap = banka.hesapGetir("TR100");
        assertEquals(4500.0, hesap.getBakiye());
    }

    @Test
    void ikiHesapArasindaTransferBasariylaGerceklesmeli() {
        banka.transferYap("TR100", "TR200", 1200.0, ornekTarih);

        assertEquals(2800.0, banka.hesapGetir("TR100").getBakiye());
        assertEquals(4200.0, banka.hesapGetir("TR200").getBakiye());

        List<Islem> gonderenGecmisi = banka.islemGecmisiniGetir("TR100");
        List<Islem> aliciGecmisi = banka.islemGecmisiniGetir("TR200");

        assertEquals(1, gonderenGecmisi.size());
        assertEquals(IslemTuru.TRANSFER_GIDEN, gonderenGecmisi.get(0).getTur());
        assertEquals(1, aliciGecmisi.size());
        assertEquals(IslemTuru.TRANSFER_GELEN, aliciGecmisi.get(0).getTur());
    }

    @Test
    void ayniHesabaTransferYapildigindaHataFirlatmali() {
        assertThrows(BankaException.class, () ->
                banka.transferYap("TR100", "TR100", 500.0, ornekTarih));
    }

    @Test
    void gecersizTutarlaTransferYapildigindaHataFirlatmali() {
        assertThrows(GecersizTutarException.class, () ->
                banka.transferYap("TR100", "TR200", 0, ornekTarih));
        assertThrows(GecersizTutarException.class, () ->
                banka.transferYap("TR100", "TR200", -100.0, ornekTarih));
    }

    @Test
    void yetersizBakiyedeTransferBasarisizOlmaliVeAliciBakiyesiDegismemeli() {
        // TR200 tasarruf hesabı 3000 TL bakiyeye sahip, 500 TL alt limit var -> en fazla 2500 TL gönderebilir
        assertThrows(YetersizBakiyeException.class, () ->
                banka.transferYap("TR200", "TR100", 2600.0, ornekTarih));

        // Atomik işlem kontrolü: İki hesabın da bakiyesi değişmemiş olmalı
        assertEquals(3000.0, banka.hesapGetir("TR200").getBakiye());
        assertEquals(4000.0, banka.hesapGetir("TR100").getBakiye());
    }

    @Test
    void dondurulmusHesabaVeyaHesaptanTransferYapilamamali() {
        banka.hesabiDondur("TR200");

        assertThrows(HesapDondurulmusException.class, () ->
                banka.transferYap("TR100", "TR200", 500.0, ornekTarih));
        assertThrows(HesapDondurulmusException.class, () ->
                banka.transferYap("TR200", "TR100", 500.0, ornekTarih));
    }

    @Test
    void dondurulmusHesapAktiflestirildigindeTekrarIslemYapilabilmeli() {
        banka.hesabiDondur("TR100");
        banka.hesabiAktiflestir("TR100");

        banka.paraYatir("TR100", 500.0, ornekTarih);
        assertEquals(4500.0, banka.hesapGetir("TR100").getBakiye());
    }

    @Test
    void bankaUzerindenAylikFaizUygulanabilmeli() {
        banka.aylikFaizUygula("TR100", ornekTarih); // Vadesiz %0.5 -> 4000 + 20 = 4020
        banka.aylikFaizUygula("TR200", ornekTarih); // Tasarruf %3.0 -> 3000 + 90 = 3090

        assertEquals(4020.0, banka.hesapGetir("TR100").getBakiye());
        assertEquals(3090.0, banka.hesapGetir("TR200").getBakiye());
    }

    @Test
    void transferdeHesapNumaralariNullVerildigindeHataFirlatmali() {
        assertThrows(HesapBulunamadiException.class, () ->
                banka.transferYap(null, "TR200", 100.0, ornekTarih));
        assertThrows(HesapBulunamadiException.class, () ->
                banka.transferYap("TR100", null, 100.0, ornekTarih));
    }
}