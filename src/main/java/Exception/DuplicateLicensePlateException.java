package Exception;

public class DuplicateLicensePlateException extends Exception {
    public DuplicateLicensePlateException(String licensePlate) {
        super("Ez a rendszám már szerepel a flottában: " + licensePlate);
    }
}
