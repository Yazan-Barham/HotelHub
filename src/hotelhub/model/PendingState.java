package hotelhub.model;

public final class PendingState implements BookingState {
    @Override public String name() { return "PENDING"; }
    @Override public BookingState pay() { return new ConfirmedState(); }
    @Override public BookingState cancel() { return new CancelledState(); }
}
