package Exception;

public class VehicleNotFoundException extends Exception {
    public VehicleNotFoundException(String licensePlate) {
        super("Nem található jármű a megadott rendszámmal: " + licensePlate);
    }
}