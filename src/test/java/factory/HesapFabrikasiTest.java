package factory;

import exception.BankaException;
import model.Hesap;
import model.HesapTuru;
import model.Musteri;
import model.TasarrufHesap;
import model.VadesizHesap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HesapFabrikasiTest {

    private HesapFabrikasi fabrika;
    private Musteri musteri;

    @BeforeEach
    void setUp() {
        fabrika = new HesapFabrikasi();
        musteri = new Musteri("M001", "Tunahan Bayazıt");
    }

    @Test
    void vadesizTurVerildigindeVadesizHesapUretmeli() {
        Hesap hesap = fabrika.hesapOlustur(HesapTuru.VADESIZ, "TR01", musteri, 1000.0);

        assertInstanceOf(VadesizHesap.class, hesap);
        assertEquals("TR01", hesap.getHesapNo());
        assertEquals(1000.0, hesap.getBakiye());
    }

    @Test
    void tasarrufTurVerildigindeTasarrufHesapUretmeli() {
        Hesap hesap = fabrika.hesapOlustur(HesapTuru.TASARRUF, "TR02", musteri, 2500.0);

        assertInstanceOf(TasarrufHesap.class, hesap);
        assertEquals("TR02", hesap.getHesapNo());
        assertEquals(2500.0, hesap.getBakiye());
    }

    @Test
    void hesapTuruNullVerildigindeHataFirlatmali() {
        assertThrows(BankaException.class, () ->
                fabrika.hesapOlustur(null, "TR03", musteri, 1000.0));
    }
}