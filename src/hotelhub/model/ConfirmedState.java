package hotelhub.model;

import java.time.LocalDate;

public final class ConfirmedState implements BookingState {
    @Override public String name() { return "CONFIRMED"; }
    @Override public boolean countsRevenue() { return true; }
    @Override public boolean refundable() { return true; }
    @Override public BookingState cancel() { return new CancelledState(); }

    @Override public BookingState checkIn(Booking booking, LocalDate today) {
        if (!today.equals(booking.dates().checkIn())) {
            throw new InvalidStateTransitionException("Check-in is allowed only on the check-in date.");
        }
        if (!Room.AVAILABLE.equals(booking.room().status())) {
            throw new RoomNotAvailableException("Room must be available and clean before check-in.");
        }
        return new CheckedInState();
    }

    @Override public BookingState noShow(DateRange dates, LocalDate today) {
        if (today.isBefore(dates.checkIn())) {
            throw new InvalidStateTransitionException("No-show is allowed on or after the check-in date.");
        }
        return new NoShowState();
    }
}
