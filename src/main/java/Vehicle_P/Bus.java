package Vehicle_P;

public class Bus extends Vehicle implements PersonalTransport {
    private final int passengerCapacity;
    private final boolean hasAirConditioning;

    public Bus(String licensePlate, String brand, int year, double baseDailyRate,
               EquipmentLevel equipmentLevel, int passengerCapacity, boolean hasAirConditioning) {
        super(licensePlate, brand, year, baseDailyRate, equipmentLevel);
        if (passengerCapacity < 10 || passengerCapacity > 100) {
            throw new IllegalArgumentException("Egy busz férőhelye 10 és 100 között lehet.");
        }
        this.passengerCapacity = passengerCapacity;
        this.hasAirConditioning = hasAirConditioning;
    }

    @Override
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public boolean hasAirConditioning() {
        return hasAirConditioning;
    }

    @Override
    public double calculateDailyRate() {
        double rate = getBaseDailyRate() * getEquipmentLevel().getRateMultiplier();
        double acFee = hasAirConditioning ? 5000.0 : 0.0;
        return rate + acFee + (passengerCapacity * 200.0);
    }

    @Override
    public String toString() {
        return String.format("[BUS] %s | %d fő, %s",
                super.toString(), passengerCapacity, hasAirConditioning ? "klímás" : "klíma nélküli");
    }
}