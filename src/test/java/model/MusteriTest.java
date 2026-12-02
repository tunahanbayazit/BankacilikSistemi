package model;

import exception.BankaException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MusteriTest {

    @Test
    void gecerliBilgilerleMusteriOlusturulabilmeli() {
        Musteri musteri = new Musteri("M001", "Tunahan Bayazıt");

        assertEquals("M001", musteri.getMusteriNo());
        assertEquals("Tunahan Bayazıt", musteri.getAdSoyad());
    }

    @Test
    void bosMusteriNoIleOlusturulmayaCalisildigindaHataFirlatmali() {
        assertThrows(BankaException.class, () -> new Musteri("", "Tunahan Bayazıt"));
        assertThrows(BankaException.class, () -> new Musteri(null, "Tunahan Bayazıt"));
    }

    @Test
    void bosAdSoyadIleOlusturulmayaCalisildigindaHataFirlatmali() {
        assertThrows(BankaException.class, () -> new Musteri("M001", "   "));
        assertThrows(BankaException.class, () -> new Musteri("M001", null));
    }
}