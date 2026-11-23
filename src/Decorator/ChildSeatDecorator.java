package Decorator;

public class ChildSeatDecorator extends RentalDecorator {
    private static final double DAILY_FEE = 1500.0;

    public ChildSeatDecorator(RentalOption wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + "\n  + Gyerekülés (+1 500 Ft/nap)";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + (DAILY_FEE * getDays());
    }
}