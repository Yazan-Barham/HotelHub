package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.BookingState;

public final class BookingChange {
    private final Booking booking;
    private final BookingState before;
    private final BookingState after;

    public BookingChange(Booking booking, BookingState before, BookingState after) {
        this.booking = booking;
        this.before = before;
        this.after = after;
    }

    public Booking booking() {
        return booking;
    }

    public BookingState before() {
        return before;
    }

    public BookingState after() {
        return after;
    }
}
