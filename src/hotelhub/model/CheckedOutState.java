package hotelhub.model;

public final class CheckedOutState implements BookingState {
    @Override public String name() { return "CHECKED_OUT"; }
    @Override public boolean countsRevenue() { return true; }
}
