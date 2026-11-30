package factory;

import exception.BankaException;
import model.Hesap;
import model.HesapTuru;
import model.Musteri;
import model.TasarrufHesap;
import model.VadesizHesap;

public class HesapFabrikasi {
    public Hesap hesapOlustur(HesapTuru tur, String hesapNo, Musteri musteri, double baslangicBakiye) {
        if (tur == null) {
            throw new BankaException("Hesap türü belirtilmelidir.");
        }
        return switch (tur) {
            case VADESIZ -> new VadesizHesap(hesapNo, musteri, baslangicBakiye);
            case TASARRUF -> new TasarrufHesap(hesapNo, musteri, baslangicBakiye);
        };
    }
}