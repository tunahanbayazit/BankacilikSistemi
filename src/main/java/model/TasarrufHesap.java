package model;

import exception.YetersizBakiyeException;
import strategy.TasarrufFaizStratejisi;

public class TasarrufHesap extends Hesap {
    private static final double MINIMUM_BAKIYE = 500.0;

    public TasarrufHesap(String hesapNo, Musteri sahip, double baslangicBakiye) {
        super(hesapNo, sahip, baslangicBakiye, new TasarrufFaizStratejisi());
    }

    @Override
    protected void cekimKuraliKontrolEt(double tutar) {
        if (getBakiye() - tutar < MINIMUM_BAKIYE) {
            throw new YetersizBakiyeException("Tasarruf hesabında en az " + MINIMUM_BAKIYE + " TL bakiye kalmalıdır.");
        }
    }
}