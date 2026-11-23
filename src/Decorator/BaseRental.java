package Decorator;

import Strategy.PricingStrategy;
import Vehicle_P.Vehicle;


public class BaseRental implements RentalOption {
    private final Vehicle vehicle;
    private final int days;
    private final PricingStrategy strategy;

    public BaseRental(Vehicle vehicle, int days, PricingStrategy strategy) {
        if (days <= 0) {
            throw new IllegalArgumentException("A bérlési napok számának pozitívnak kell lennie.");
        }
        this.vehicle = vehicle;
        this.days = days;
        this.strategy = strategy;
    }

    @Override
    public String getDescription() {
        return String.format("%s (%s) - %d nap [%s]",
                vehicle.getLicensePlate(), vehicle.getBrand(), days, strategy.getName());
    }

    @Override
    public double getCost() {
        return strategy.calculateTotal(vehicle, days);
    }

    @Override
    public int getDays() {
        return days;
    }
}
