package exception;

public class BankaException extends RuntimeException {
    public BankaException(String mesaj) {
        super(mesaj);
    }
}