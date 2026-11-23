package Vehicle_P;

public class Car extends Vehicle implements PersonalTransport {
    private final int passengerCapacity;
    private final boolean automatic;

    public Car(String licensePlate, String brand, int year, double baseDailyRate,
               EquipmentLevel equipmentLevel, int passengerCapacity, boolean automatic) {
        super(licensePlate, brand, year, baseDailyRate, equipmentLevel);
        if (passengerCapacity < 1 || passengerCapacity > 9) {
            throw new IllegalArgumentException("Egy személyautó férőhelye 1 és 9 között lehet.");
        }
        this.passengerCapacity = passengerCapacity;
        this.automatic = automatic;
    }

    @Override
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public boolean isAutomatic() {
        return automatic;
    }

    @Override
    public double calculateDailyRate() {
        double rate = getBaseDailyRate() * getEquipmentLevel().getRateMultiplier();
        return automatic ? rate * 1.15 : rate;
    }

    @Override
    public String toString() {
        return String.format("[CAR] %s | %d fő, %s váltó",
                super.toString(), passengerCapacity, automatic ? "automata" : "manuális");
    }
}
