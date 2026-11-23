package Strategy;

import Vehicle_P.Vehicle;

public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public String getName() {
        return "Normál díjszabás";
    }

    @Override
    public double calculateTotal(Vehicle vehicle, int days) {
        return vehicle.calculateDailyRate() * days;
    }
}
