package Vehicle_P;

public abstract class Vehicle implements Comparable<Vehicle> {
    private final String licensePlate;
    private final String brand;
    private final int year;
    private double baseDailyRate;
    private EquipmentLevel equipmentLevel;

    protected Vehicle(String licensePlate, String brand, int year,
                      double baseDailyRate, EquipmentLevel equipmentLevel) {
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("A rendszám nem lehet üres.");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("A márka nem lehet üres.");
        }
        if (year < 1950) {
            throw new IllegalArgumentException("Érvénytelen évjárat: " + year);
        }
        if (baseDailyRate <= 0) {
            throw new IllegalArgumentException("Az alap napidíjnak pozitívnak kell lennie.");
        }
        if (equipmentLevel == null) {
            throw new IllegalArgumentException("A felszereltségi szint nem lehet null.");
        }

        this.licensePlate = licensePlate.trim().toUpperCase();
        this.brand = brand.trim();
        this.year = year;
        this.baseDailyRate = baseDailyRate;
        this.equipmentLevel = equipmentLevel;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public int getYear() {
        return year;
    }

    public double getBaseDailyRate() {
        return baseDailyRate;
    }

    public void setBaseDailyRate(double baseDailyRate) {
        if (baseDailyRate <= 0) {
            throw new IllegalArgumentException("Az alap napidíjnak pozitívnak kell lennie.");
        }
        this.baseDailyRate = baseDailyRate;
    }

    public EquipmentLevel getEquipmentLevel() {
        return equipmentLevel;
    }

    public void setEquipmentLevel(EquipmentLevel equipmentLevel) {
        if (equipmentLevel == null) {
            throw new IllegalArgumentException("A felszereltségi szint nem lehet null.");
        }
        this.equipmentLevel = equipmentLevel;
    }

    public abstract double calculateDailyRate();

    @Override
    public int compareTo(Vehicle other) {
        return this.licensePlate.compareToIgnoreCase(other.licensePlate);
    }

    @Override
    public String toString() {
        return String.format("%s | %s (%d) | Felszereltség: %s | Napi díj: %.0f Ft",
                licensePlate, brand, year, equipmentLevel.getDisplayName(), calculateDailyRate());
    }
}