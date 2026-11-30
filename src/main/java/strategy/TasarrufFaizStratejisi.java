package strategy;

public class TasarrufFaizStratejisi implements FaizStratejisi {
    private static final double AYLIK_ORAN = 0.03; // %3.0

    @Override
    public double faizHesapla(double bakiye) {
        return bakiye * AYLIK_ORAN;
    }
}