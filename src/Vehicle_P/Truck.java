package Vehicle_P;

public class Truck extends Vehicle implements CargoTransport {
    private final double maxLoadKg;

    public Truck(String licensePlate, String brand, int year, double baseDailyRate,
                 EquipmentLevel equipmentLevel, double maxLoadKg) {
        super(licensePlate, brand, year, baseDailyRate, equipmentLevel);
        if (maxLoadKg <= 0 || maxLoadKg > 40000) {
            throw new IllegalArgumentException("A teherbírás 0 és 40000 kg között lehet.");
        }
        this.maxLoadKg = maxLoadKg;
    }

    @Override
    public double getMaxLoadKg() {
        return maxLoadKg;
    }

    @Override
    public double calculateDailyRate() {
        double rate = getBaseDailyRate() * getEquipmentLevel().getRateMultiplier();
        double tons = Math.ceil(maxLoadKg / 1000.0);
        return rate + (tons * 1500.0);
    }

    @Override
    public String toString() {
        return String.format("[TRUCK] %s | Max terhelés: %.0f kg",
                super.toString(), maxLoadKg);
    }
}