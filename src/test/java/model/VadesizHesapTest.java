package model;

import exception.BankaException;
import exception.GecersizTutarException;
import exception.HesapDondurulmusException;
import exception.YetersizBakiyeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class VadesizHesapTest {

    private Musteri musteri;
    private VadesizHesap hesap;
    private final LocalDate ornekTarih = LocalDate.of(2026, 12, 2);

    @BeforeEach
    void setUp() {
        musteri = new Musteri("M001", "Tunahan Bayazıt");
        hesap = new VadesizHesap("TR01", musteri, 5000.0);
    }

    @Test
    void negatifBaslangicBakiyesiIleHesapAcilamamali() {
        assertThrows(GecersizTutarException.class, () -> new VadesizHesap("TR02", musteri, -100.0));
    }

    @Test
    void paraYatirildigindaBakiyeArtmaliVeIslemKaydedilmeli() {
        hesap.paraYatir(1500.0, ornekTarih);

        assertEquals(6500.0, hesap.getBakiye());
        assertEquals(1, hesap.getIslemGecmisi().size());
        assertEquals(IslemTuru.PARA_YATIRMA, hesap.getIslemGecmisi().get(0).getTur());
    }

    @Test
    void sifirVeyaNegatifTutarYatirildigindaHataFirlatmali() {
        assertThrows(GecersizTutarException.class, () -> hesap.paraYatir(0, ornekTarih));
        assertThrows(GecersizTutarException.class, () -> hesap.paraYatir(-250.0, ornekTarih));
    }

    @Test
    void tarihNullVerildigindeHataFirlatmali() {
        assertThrows(BankaException.class, () -> hesap.paraYatir(500.0, null));
    }

    @Test
    void limitDahilindeParaCekildigindeBakiyeAzalmali() {
        hesap.paraCek(2000.0, ornekTarih);

        assertEquals(3000.0, hesap.getBakiye());
        assertEquals(IslemTuru.PARA_CEKME, hesap.getIslemGecmisi().get(0).getTur());
    }

    @Test
    void bakiyedenFazlaParaCekildigindeYetersizBakiyeHatasiFirlatmali() {
        assertThrows(YetersizBakiyeException.class, () -> hesap.paraCek(6000.0, ornekTarih));
    }

    @Test
    void gunlukCekimLimitiAsildigindaHataFirlatmali() {
        hesap.paraYatir(10000.0, ornekTarih); // Bakiye 15.000 TL oldu
        assertThrows(BankaException.class, () -> hesap.paraCek(10001.0, ornekTarih));
    }

    @Test
    void dondurulmusHesaptaIslemYapildigindaHataFirlatmali() {
        hesap.dondur();

        assertTrue(hesap.isDondurulmus());
        assertThrows(HesapDondurulmusException.class, () -> hesap.paraYatir(500.0, ornekTarih));
        assertThrows(HesapDondurulmusException.class, () -> hesap.paraCek(500.0, ornekTarih));
    }

    @Test
    void vadesizHesapAylikFaizOraniDogruUygulanmali() {
        // 5000 TL için %0.5 faiz = 25 TL
        hesap.aylikFaizUygula(ornekTarih);

        assertEquals(5025.0, hesap.getBakiye());
        assertEquals(IslemTuru.FAIZ_UYGULAMA, hesap.getIslemGecmisi().get(0).getTur());
    }

    @Test
    void dondurulmusHesabaFaizUygulanamamali() {
        hesap.dondur();
        assertThrows(HesapDondurulmusException.class, () -> hesap.aylikFaizUygula(ornekTarih));
    }

    @Test
    void sifirBakiyeliHesabaFaizUygulandigindaIslemKaydiOlusmamali() {
        VadesizHesap bosHesap = new VadesizHesap("TR05", musteri, 0.0);
        bosHesap.aylikFaizUygula(ornekTarih);

        assertEquals(0.0, bosHesap.getBakiye());
        assertTrue(bosHesap.getIslemGecmisi().isEmpty());
    }
}