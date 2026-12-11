package hotelhub.model;

import java.time.LocalDate;

public interface BookingState {
    String name();

    default boolean blocksDates() { return true; }
    default boolean countsRevenue() { return false; }
    default boolean refundable() { return false; }

    default BookingState pay() { throw refused("pay"); }
    default BookingState checkIn(Booking booking, LocalDate today) { throw refused("check in"); }
    default BookingState checkOut() { throw refused("check out"); }
    default BookingState cancel() { throw refused("cancel"); }
    default BookingState noShow(DateRange dates, LocalDate today) { throw refused("mark no-show"); }

    private InvalidStateTransitionException refused(String action) {
        return new InvalidStateTransitionException("Cannot " + action + " a " + name() + " booking.");
    }

}
