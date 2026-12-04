package strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FaizStratejisiTest {

    @Test
    void vadesizFaizStratejisiDogruHesaplamaYapmali() {
        FaizStratejisi strateji = new VadesizFaizStratejisi();

        assertEquals(50.0, strateji.faizHesapla(10000.0), 0.001);
        assertEquals(0.0, strateji.faizHesapla(0.0), 0.001);
    }

    @Test
    void tasarrufFaizStratejisiDogruHesaplamaYapmali() {
        FaizStratejisi strateji = new TasarrufFaizStratejisi();

        assertEquals(300.0, strateji.faizHesapla(10000.0), 0.001);
        assertEquals(0.0, strateji.faizHesapla(0.0), 0.001);
    }
}