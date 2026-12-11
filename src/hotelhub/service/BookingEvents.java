package hotelhub.service;

import hotelhub.model.Booking;
import java.util.List;

public final class BookingEvents {
    public static final String CREATED = "CREATED";
    public static final String PAID = "PAID";
    public static final String CHECKED_IN = "CHECKED_IN";
    public static final String CHECKED_OUT = "CHECKED_OUT";
    public static final String CANCELLED = "CANCELLED";
    public static final String NO_SHOW = "NO_SHOW";
    public static final String REVERSED = "REVERSED";

    private final List<BookingListener> listeners;

    public BookingEvents(List<BookingListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    public void publish(String kind, Booking booking, String state) {
        BookingEvent event = new BookingEvent(kind, booking, state);
        for (BookingListener listener : listeners) {
            listener.onBookingEvent(event);
        }
    }

}
