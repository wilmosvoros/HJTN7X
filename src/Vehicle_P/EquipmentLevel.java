package Vehicle_P;

public enum EquipmentLevel {
    BASIC("Alap", 1.0),
    COMFORT("Komfort", 1.15),
    PREMIUM("Prémium", 1.35);

    private final String displayName;
    private final double rateMultiplier;

    EquipmentLevel(String displayName, double rateMultiplier) {
        this.displayName = displayName;
        this.rateMultiplier = rateMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getRateMultiplier() {
        return rateMultiplier;
    }
}