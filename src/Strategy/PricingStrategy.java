package Strategy;

import Vehicle_P.Vehicle;

public interface PricingStrategy {
    String getName();
    double calculateTotal(Vehicle vehicle, int days);
}