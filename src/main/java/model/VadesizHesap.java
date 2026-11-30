package model;

import exception.BankaException;
import strategy.VadesizFaizStratejisi;

public class VadesizHesap extends Hesap {
    private static final double GUNLUK_CEKIM_LIMITI = 10000.0;

    public VadesizHesap(String hesapNo, Musteri sahip, double baslangicBakiye) {
        super(hesapNo, sahip, baslangicBakiye, new VadesizFaizStratejisi());
    }

    @Override
    protected void cekimKuraliKontrolEt(double tutar) {
        if (tutar > GUNLUK_CEKIM_LIMITI) {
            throw new BankaException("Vadesiz hesaptan tek seferde en fazla " + GUNLUK_CEKIM_LIMITI + " TL çekilebilir.");
        }
    }
}