package Decorator;

public class GpsDecorator extends RentalDecorator {
    private static final double DAILY_FEE = 2000.0;

    public GpsDecorator(RentalOption wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + "\n  + GPS navigáció (+2 000 Ft/nap)";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + (DAILY_FEE * getDays());
    }
}