package Strategy;

import Vehicle_P.Vehicle;

public class LongTermPricingStrategy implements PricingStrategy {
    @Override
    public String getName() {
        return "Hosszú távú bérlés (7+ nap esetén -20%)";
    }

    @Override
    public double calculateTotal(Vehicle vehicle, int days) {
        double total = vehicle.calculateDailyRate() * days;
        return days >= 7 ? total * 0.80 : total;
    }
}
