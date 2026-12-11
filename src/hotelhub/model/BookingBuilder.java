package hotelhub.model;

import java.time.LocalDate;

public final class BookingBuilder {
    private final int id;
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingExtras extras = BookingExtras.NONE;
    private Money total;

    public BookingBuilder(int id) {
        this.id = id;
    }

    public BookingBuilder guest(Guest value) {
        guest = value;
        return this;
    }

    public BookingBuilder room(Room value) {
        room = value;
        return this;
    }

    public BookingBuilder dates(LocalDate in, LocalDate out) {
        checkIn = in;
        checkOut = out;
        return this;
    }
    public BookingBuilder extras(BookingExtras value) {
        extras = value;
        return this;
    }

    public BookingBuilder total(Money value) {
        total = value;
        return this;
    }


    public Booking build() {
        if (id <= 0 || guest == null || room == null || checkIn == null || checkOut == null
                || extras == null || total == null || !total.positive()) {
            throw new DomainException("Booking requires a guest, room, valid dates and positive total.");
        }
        DateRange stay = new DateRange(checkIn, checkOut);
        return new Booking(id, guest, room, stay, extras, total);
    }
}
