package hotelhub.model;

public final class NoShowState implements BookingState {
    @Override public String name() { return "NO_SHOW"; }
    @Override public boolean blocksDates() { return false; }
}
