package Decorator;

public class FullInsuranceDecorator extends RentalDecorator {
    private static final double DAILY_FEE = 5000.0;

    public FullInsuranceDecorator(RentalOption wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + "\n  + Teljes körű biztosítás (+5 000 Ft/nap)";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + (DAILY_FEE * getDays());
    }
}