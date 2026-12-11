package hotelhub.service;

import hotelhub.model.BookingExtras;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;

public final class BookingRequest {
    private final Guest guest;
    private final int roomNumber;
    private final DateRange dates;
    private final BookingExtras extras;

    public BookingRequest(Guest guest, int roomNumber, DateRange dates, BookingExtras extras) {
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.dates = dates;
        this.extras = extras;
    }

    public Guest guest() {
        return guest;
    }

    public int roomNumber() {
        return roomNumber;
    }

    public DateRange dates() {
        return dates;
    }

    public BookingExtras extras() {
        return extras;
    }
}
