package hotelhub.model;

import hotelhub.payment.PaymentReceipt;
import java.time.LocalDate;
import java.util.Objects;

public final class Booking {
    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final BookingExtras extras;
    private final Money total;
    private BookingState state = new PendingState();
    private PaymentReceipt payment;
    private Money refund = Money.ZERO;
    private LocalDate refundedOn;

    Booking(int id, Guest guest, Room room, DateRange dates, BookingExtras extras, Money total) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extras = extras;
        this.total = total;
    }

    public int id() { return id; }
    public Guest guest() { return guest; }
    public Room room() { return room; }
    public DateRange dates() { return dates; }
    public BookingExtras extras() { return extras; }
    public Money total() { return total; }
    public BookingState state() { return state; }
    public PaymentReceipt payment() { return payment; }
    public Money refund() { return refund; }
    public LocalDate refundedOn() { return refundedOn; }

    public void recordPayment(PaymentReceipt receipt, BookingState next) {
        payment = Objects.requireNonNull(receipt);
        state = next;
    }

    public void recordCancellation(Money amount, LocalDate today, BookingState next) {
        refund = amount;
        refundedOn = null;
        if (amount.positive()) {
            refundedOn = today;
        }
        state = next;
    }

    public void transitionTo(BookingState next) {
        state = Objects.requireNonNull(next);
    }

}
