package hotelhub.model;

public final class CheckedInState implements BookingState {
    @Override public String name() { return "CHECKED_IN"; }
    @Override public boolean countsRevenue() { return true; }
    @Override public BookingState checkOut() { return new CheckedOutState(); }
}
