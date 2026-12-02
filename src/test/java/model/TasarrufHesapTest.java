package model;

import exception.YetersizBakiyeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TasarrufHesapTest {

    private TasarrufHesap tasarrufHesap;
    private final LocalDate ornekTarih = LocalDate.of(2026, 12, 2);

    @BeforeEach
    void setUp() {
        Musteri musteri = new Musteri("M002", "Tunahan Bayazıt");
        tasarrufHesap = new TasarrufHesap("TR99", musteri, 2000.0);
    }

    @Test
    void minimumBakiyeSinirinaKadarParaCekilebilmeli() {
        // 2000 TL bakiyeden 1500 TL çekilince geriye tam 500 TL (minimum limit) kalır
        tasarrufHesap.paraCek(1500.0, ornekTarih);

        assertEquals(500.0, tasarrufHesap.getBakiye());
    }

    @Test
    void minimumBakiyeAltinaDusenCekimdeHataFirlatmali() {
        // 1501 TL çekilirse bakiye 499 TL'ye düşer -> kural ihlali
        assertThrows(YetersizBakiyeException.class, () -> tasarrufHesap.paraCek(1501.0, ornekTarih));
    }

    @Test
    void tasarrufHesabiAylikFaizOraniDogruUygulanmali() {
        // 2000 TL için %3 faiz = 60 TL
        tasarrufHesap.aylikFaizUygula(ornekTarih);

        assertEquals(2060.0, tasarrufHesap.getBakiye());
        assertEquals(IslemTuru.FAIZ_UYGULAMA, tasarrufHesap.getIslemGecmisi().get(0).getTur());
    }
}