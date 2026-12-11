package hotelhub.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();

    @Override public void add(Booking booking) {
        if (bookings.putIfAbsent(booking.id(), booking) != null) {
            throw new DomainException("Duplicate booking " + booking.id());
        }
    }

    @Override public Booking get(int id) {
        Booking booking = bookings.get(id);
        if (booking == null) throw new DomainException("Unknown booking " + id);
        return booking;
    }

    @Override public void remove(int id) { bookings.remove(id); }

    @Override public List<Booking> all() { return List.copyOf(bookings.values()); }
}
