package Decorator;

public abstract class RentalDecorator implements RentalOption {
    protected final RentalOption wrapped;

    protected RentalDecorator(RentalOption wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public int getDays() {
        return wrapped.getDays();
    }
}