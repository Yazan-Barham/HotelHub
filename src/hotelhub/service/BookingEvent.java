package hotelhub.service;

import hotelhub.model.Booking;

public final class BookingEvent {
    private final String kind;
    private final Booking booking;
    private final String state;

    public BookingEvent(String kind, Booking booking, String state) {
        this.kind = kind;
        this.booking = booking;
        this.state = state;
    }

    public String kind() {
        return kind;
    }

    public Booking booking() {
        return booking;
    }

    public String state() {
        return state;
    }

    public String summary() {
        return kind + " booking #" + booking.id() + " (" + state + ")";
    }
}
