package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.BookingBuilder;
import hotelhub.model.BookingRepository;
import hotelhub.model.BookingState;
import hotelhub.model.DateRange;
import hotelhub.model.InvalidStateTransitionException;
import hotelhub.model.Money;
import hotelhub.model.Room;
import hotelhub.model.RoomNotAvailableException;
import hotelhub.model.RoomRepository;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RefundPolicy;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class BookingService {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final PricingService pricing;
    private final PaymentService payments;
    private final Map<String, RefundPolicy> refunds;
    private final BookingEvents events;
    private final Housekeeping housekeeping;
    private final Clock clock;
    private int nextId = 1;

    public BookingService(RoomRepository rooms, BookingRepository bookings, PricingService pricing,
                          PaymentService payments, Map<String, RefundPolicy> refunds,
                          BookingEvents events, Housekeeping housekeeping, Clock clock) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.pricing = pricing;
        this.payments = payments;
        this.refunds = Map.copyOf(refunds);
        this.events = events;
        this.housekeeping = housekeeping;
        this.clock = clock;
    }

    public Booking create(BookingRequest request) {
        Room room = rooms.get(request.roomNumber());
        verifyAvailability(room, request.dates(), 0);
        Money total = pricing.quote(room, request.dates(), request.guest(), request.extras());
        BookingBuilder builder = new BookingBuilder(nextId);
        builder.guest(request.guest());
        builder.room(room);
        builder.dates(request.dates().checkIn(), request.dates().checkOut());
        builder.extras(request.extras());
        builder.total(total);
        Booking booking = builder.build();

        nextId++;
        return saveCreated(booking);
    }

    public Booking restoreCreated(Booking booking) {
        verifyAvailability(booking.room(), booking.dates(), booking.id());
        return saveCreated(booking);
    }

    private Booking saveCreated(Booking booking) {
        bookings.add(booking);
        publish(BookingEvents.CREATED, booking);
        return booking;
    }

    public void undoCreate(Booking booking, BookingState createdState) {
        ensureCurrent(booking, createdState);
        bookings.remove(booking.id());
        events.publish(BookingEvents.REVERSED, booking, "REMOVED");
    }

    public void pay(int id) {
        Booking booking = bookings.get(id);
        BookingState next = booking.state().pay();
        booking.recordPayment(payments.charge(booking), next);
        publish(BookingEvents.PAID, booking);
    }

    public BookingChange checkIn(int id) {
        Booking booking = bookings.get(id);
        BookingState next = booking.state().checkIn(booking, today());
        booking.room().setStatus(Room.OCCUPIED);
        return transition(booking, next, BookingEvents.CHECKED_IN);
    }

    public BookingChange checkOut(int id) {
        Booking booking = bookings.get(id);
        BookingState next = booking.state().checkOut();
        booking.room().setStatus(Room.DIRTY);
        return transition(booking, next, BookingEvents.CHECKED_OUT);
    }

    public BookingChange cancel(int id) {
        Booking booking = bookings.get(id);
        BookingState current = booking.state();
        BookingState next = current.cancel();
        LocalDate date = today();
        Money refund = Money.ZERO;
        if (current.refundable()) {
            RefundPolicy refundPolicy = refunds.get(booking.guest().membership());
            refund = refundPolicy.calculate(booking, date);
        }

        if (refund.positive()) {
            payments.refund(booking.payment(), refund);
        }
        booking.recordCancellation(refund, date, next);
        publish(BookingEvents.CANCELLED, booking);
        return new BookingChange(booking, current, next);
    }

    public void noShow(int id) {
        Booking booking = bookings.get(id);
        transition(booking, booking.state().noShow(booking.dates(), today()), BookingEvents.NO_SHOW);
    }

    public void undoCheckIn(BookingChange change) {
        Booking booking = change.booking();
        ensureCurrent(booking, change.after());
        booking.room().setStatus(Room.AVAILABLE);
        transition(booking, change.before(), BookingEvents.REVERSED);
    }

    public void undoCheckOut(BookingChange change) {
        Booking booking = change.booking();
        ensureCurrent(booking, change.after());
        if (!Room.DIRTY.equals(booking.room().status())) {
            throw new InvalidStateTransitionException("Cannot undo check-out after the room has been cleaned.");
        }
        housekeeping.removeUnfinished(booking.id());
        booking.room().setStatus(Room.OCCUPIED);
        transition(booking, change.before(), BookingEvents.REVERSED);
    }

    public void undoCancel(BookingChange change) {
        Booking booking = change.booking();
        ensureCurrent(booking, change.after());
        if (booking.refund().positive()) {
            throw new InvalidStateTransitionException("Cannot undo: a refund has already been paid.");
        }
        verifyAvailability(booking.room(), booking.dates(), booking.id());
        transition(booking, change.before(), BookingEvents.REVERSED);
    }

    public List<Booking> all() { return bookings.all(); }

    private void verifyAvailability(Room room, DateRange dates, int ignoredId) {
        if (Room.MAINTENANCE.equals(room.status())) {
            throw new RoomNotAvailableException("Room " + room.number() + " is under maintenance.");
        }
        for (Booking existing : bookings.all()) {
            if (existing.id() != ignoredId && existing.room().number() == room.number()
                    && existing.state().blocksDates() && existing.dates().overlaps(dates)) {
                throw new RoomNotAvailableException("Room " + room.number() + " is not available for these dates.");
            }
        }
    }

    private void ensureCurrent(Booking booking, BookingState expected) {
        if (bookings.get(booking.id()) != booking || booking.state() != expected) {
            throw new InvalidStateTransitionException("Cannot undo: the booking changed after this command.");
        }
    }

    private LocalDate today() { return LocalDate.now(clock); }

    private BookingChange transition(Booking booking, BookingState next, String kind) {
        BookingState before = booking.state();
        booking.transitionTo(next);
        publish(kind, booking);
        return new BookingChange(booking, before, next);
    }

    private void publish(String kind, Booking booking) {
        events.publish(kind, booking, booking.state().name());
    }
}
