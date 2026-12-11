package hotelhub.model;

public final class CancelledState implements BookingState {
    @Override public String name() { return "CANCELLED"; }
    @Override public boolean blocksDates() { return false; }
}
