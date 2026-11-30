package strategy;

public class VadesizFaizStratejisi implements FaizStratejisi {
    private static final double AYLIK_ORAN = 0.005; // %0.5

    @Override
    public double faizHesapla(double bakiye) {
        return bakiye * AYLIK_ORAN;
    }
}