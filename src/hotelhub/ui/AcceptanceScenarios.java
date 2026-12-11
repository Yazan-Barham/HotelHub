package hotelhub.ui;

import hotelhub.Hotel;
import hotelhub.Main;
import hotelhub.model.Booking;
import hotelhub.model.BookingExtras;
import hotelhub.model.DateRange;
import hotelhub.model.DomainException;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.InvalidStateTransitionException;
import hotelhub.model.RoomNotAvailableException;
import hotelhub.payment.PaymentDeclinedException;
import hotelhub.pricing.RamadanPricingPolicy;
import hotelhub.service.BookingRequest;
import hotelhub.service.CancelBookingCommand;
import hotelhub.service.CheckInCommand;
import hotelhub.service.CheckOutCommand;
import hotelhub.service.CreateBookingCommand;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;

public final class AcceptanceScenarios {
    private final Path roomsFile;
    private final PrintStream out;
    private int passed;
    private int total;

    public AcceptanceScenarios(Path roomsFile, PrintStream out) {
        this.roomsFile = roomsFile;
        this.out = out;
    }

    public boolean run() {
        passed = 0;
        total = 0;
        check("P1", "174.00");
        check("P2", "231.42");
        check("P3", "1702.56");
        check("P4", "266.22");
        check("P5", "231.42");
        check("Y1", "CONFIRMED");
        check("Y2", "3784.50; declined for over limit; PENDING");
        check("Y3", "CONFIRMED");
        check("R1", "174.00");
        check("R2", "87.00");
        check("R3", "0.00");
        check("R4", "1702.56");
        check("R5", "CANCELLED; unpaid; refund 0.00");
        check("L1", "Rejected: overlap");
        check("L2", "Accepted");
        check("L3", "Rejected: maintenance");
        check("L4", "Rejected: invalid state");
        check("L5", "CHECKED_OUT; DIRTY; 1 task; 4 emails; 4 SMS; 4 audited events");
        check("U1", "CHECKED_IN; OCCUPIED; 0 tasks");
        check("U2", "CHECKED_OUT; DIRTY; 1 task");
        check("L6", "AVAILABLE; task completed");
        check("L7", "1 email; 0 SMS");
        check("L8", "Rejected: invalid email");
        check("U3", "Refused: refund paid");
        out.printf("Appendix A: %d/%d passed%n", passed, total);
        return passed == total;
    }

    private void check(String id, String expected) {
        total++;
        String actual;
        try {
            actual = runCase(id);
        } catch (RuntimeException error) {
            actual = error.toString();
        }

        String result = "FAIL";
        if (expected.equals(actual)) {
            passed++;
            result = "PASS";
        }
        out.printf("%s %s | expected: %s | actual: %s%n", id, result, expected, actual);
    }

    private String runCase(String id) {
        // The switch selects an Appendix A test case, using its printed ID.
        switch (id) {
            case "P1":
                return singleStay(fresh()).total().toString();
            case "P2":
                return silverStay(fresh()).total().toString();
            case "P3":
                return goldStay(fresh()).total().toString();
            case "P4":
                Hotel ramadan = fresh();
                ramadan.pricing().use(new RamadanPricingPolicy());
                return create(ramadan, 202, Guest.REGULAR, "2026-02-15", 3, BookingExtras.NONE, "").total().toString();
            case "P5":
                Hotel pricing = fresh();
                Booking existing = silverStay(pricing);
                pricing.pricing().use(new RamadanPricingPolicy());
                return existing.total().toString();
            case "Y1":
                Hotel payment = fresh();
                Booking payable = singleStay(payment);
                payment.bookings().pay(payable.id());
                return payable.state().name();
            case "Y2":
                return paymentLimit(false);
            case "Y3":
                return paymentLimit(true);
            case "R1":
                return refund("2026-03-01", false);
            case "R2":
                return refund("2026-03-06", false);
            case "R3":
                return refund("2026-03-09", false);
            case "R4":
                return refund("2026-06-30", true);
            case "R5":
                Hotel unpaid = fresh();
                Booking pending = singleStay(unpaid);
                cancel(unpaid, pending);
                if (pending.payment() != null) {
                    return "Unexpected payment";
                }
                return pending.state().name() + "; unpaid; refund " + pending.refund();
            case "L1":
                return availability("2026-03-12");
            case "L2":
                return availability("2026-03-13");
            case "L3":
                return maintenance();
            case "L4":
                return unpaidCheckIn();
            case "L5":
            case "L6":
            case "U1":
            case "U2":
                return checkOut(id);
            case "L7":
                return missingPhone();
            case "L8":
                return invalidEmail();
            case "U3":
                return undoPaidRefund();
            default:
                throw new IllegalArgumentException("Unknown acceptance scenario " + id);
        }
    }

    private String paymentLimit(boolean retry) {
        Hotel hotel = fresh();
        Booking suite = create(hotel, 301, Guest.REGULAR, "2026-11-01", 20, BookingExtras.NONE, "");
        hotel.payments().use("GlobalPay");
        try {
            hotel.bookings().pay(suite.id());
            return "Accepted unexpectedly";
        } catch (PaymentDeclinedException error) {
            if (!error.getMessage().contains("exceeds its payment limit")) {
                throw error;
            }
            out.println("  " + error.getMessage());
        }

        if (retry) {
            hotel.payments().use("PayFast");
            hotel.bookings().pay(suite.id());
            return suite.state().name();
        }

        return suite.total() + "; declined for over limit; " + suite.state().name();
    }

    private String refund(String day, boolean gold) {
        Hotel hotel = createHotel(ScenarioClock.fixedOn(day));
        Booking booking;
        if (gold) {
            booking = goldStay(hotel);
        } else {
            booking = singleStay(hotel);
        }
        hotel.bookings().pay(booking.id());
        hotel.payments().use("GlobalPay");
        cancel(hotel, booking);
        return booking.refund().toString();
    }

    private String availability(String newArrival) {
        Hotel hotel = fresh();
        create(hotel, 201, Guest.REGULAR, "2026-03-10", 3, BookingExtras.NONE, "");
        try {
            create(hotel, 201, Guest.REGULAR, newArrival, 2, BookingExtras.NONE, "");
            return "Accepted";
        } catch (RoomNotAvailableException error) {
            return expectedRejection(error, "not available", "Rejected: overlap");
        }
    }

    private String maintenance() {
        try {
            create(fresh(), 302, Guest.REGULAR, "2026-03-10", 1, BookingExtras.NONE, "");
            return "Accepted unexpectedly";
        } catch (RoomNotAvailableException error) {
            return expectedRejection(error, "under maintenance", "Rejected: maintenance");
        }
    }

    private String unpaidCheckIn() {
        Hotel hotel = fresh();
        Booking booking = singleStay(hotel);
        try {
            hotel.commands().execute(new CheckInCommand(hotel.bookings(), booking.id()));
            return "Accepted unexpectedly";
        } catch (InvalidStateTransitionException error) {
            return expectedRejection(error, "PENDING", "Rejected: invalid state");
        }
    }

    private String checkOut(String id) {
        ScenarioClock clock = new ScenarioClock();
        Hotel hotel = createHotel(clock);
        Booking booking = create(hotel, 101, Guest.REGULAR, "2026-03-10", 3, BookingExtras.NONE, "0590000000");
        hotel.bookings().pay(booking.id());
        hotel.commands().execute(new CheckInCommand(hotel.bookings(), booking.id()));
        clock.setDate("2026-03-13");
        hotel.commands().execute(new CheckOutCommand(hotel.bookings(), booking.id()));

        switch (id) {
            case "L5":
                return snapshot(hotel, booking) + "; " + hotel.email().sent() + " emails; "
                        + hotel.sms().sent() + " SMS; " + countLifecycleEvents(hotel) + " audited events";
            case "L6":
                hotel.housekeeping().clean(booking.id());
                if (hotel.housekeeping().all().get(0).completed()) {
                    return booking.room().status() + "; task completed";
                }
                return booking.room().status() + "; task pending";
            case "U1":
                hotel.commands().undo();
                return snapshot(hotel, booking);
            case "U2":
                hotel.commands().undo();
                hotel.commands().redo();
                return snapshot(hotel, booking);
            default:
                throw new IllegalArgumentException("Unknown checkout scenario " + id);
        }
    }

    private int countLifecycleEvents(Hotel hotel) {
        int count = 0;
        for (String entry : hotel.audit().entries()) {
            if (entry.startsWith("CREATED booking #") || entry.startsWith("PAID booking #")
                    || entry.startsWith("CHECKED_IN booking #") || entry.startsWith("CHECKED_OUT booking #")) {
                count++;
            }
        }
        return count;
    }

    private String missingPhone() {
        Hotel hotel = fresh();
        Booking booking = singleStay(hotel);
        int oldEmails = hotel.email().sent();
        int oldSms = hotel.sms().sent();
        hotel.bookings().pay(booking.id());
        return (hotel.email().sent() - oldEmails) + " email; " + (hotel.sms().sent() - oldSms) + " SMS";
    }

    private String invalidEmail() {
        try {
            new Email("ahmad.mail.com");
            return "Accepted unexpectedly";
        } catch (DomainException error) {
            return expectedRejection(error, "Invalid email", "Rejected: invalid email");
        }
    }

    private String undoPaidRefund() {
        Hotel hotel = createHotel(ScenarioClock.fixedOn("2026-03-01"));
        Booking booking = singleStay(hotel);
        hotel.bookings().pay(booking.id());
        cancel(hotel, booking);
        if (!booking.refund().toString().equals("174.00")) {
            return "Unexpected refund " + booking.refund();
        }

        try {
            hotel.commands().undo();
            return "Accepted unexpectedly";
        } catch (InvalidStateTransitionException error) {
            return expectedRejection(error, "refund has already been paid", "Refused: refund paid");
        }
    }

    private String expectedRejection(RuntimeException error, String message, String label) {
        if (!error.getMessage().contains(message)) {
            throw error;
        }
        out.println("  " + error.getMessage());
        return label;
    }

    private String snapshot(Hotel hotel, Booking booking) {
        int tasks = hotel.housekeeping().all().size();
        String taskLabel = " tasks";
        if (tasks == 1) {
            taskLabel = " task";
        }
        return booking.state().name() + "; " + booking.room().status() + "; " + tasks + taskLabel;
    }

    private void cancel(Hotel hotel, Booking booking) {
        hotel.commands().execute(new CancelBookingCommand(hotel.bookings(), booking.id()));
    }

    private Booking singleStay(Hotel hotel) {
        return create(hotel, 101, Guest.REGULAR, "2026-03-10", 3, BookingExtras.NONE, "");
    }

    private Booking silverStay(Hotel hotel) {
        return create(hotel, 201, Guest.SILVER, "2026-11-05", 2, new BookingExtras(true, false, false, ""), "");
    }

    private Booking goldStay(Hotel hotel) {
        return create(hotel, 301, Guest.GOLD, "2026-07-01", 8, new BookingExtras(false, true, true, ""), "");
    }

    private Booking create(Hotel hotel, int room, String membership, String checkIn, int nights,
                           BookingExtras extras, String phone) {
        LocalDate in = LocalDate.parse(checkIn);
        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"), phone, membership);
        BookingRequest request = new BookingRequest(guest, room, new DateRange(in, in.plusDays(nights)), extras);
        CreateBookingCommand command = new CreateBookingCommand(hotel.bookings(), request);
        hotel.commands().execute(command);
        return command.booking();
    }

    private Hotel fresh() {
        return createHotel(ScenarioClock.fixedOn("2026-03-10"));
    }

    private Hotel createHotel(Clock clock) {
        return Main.createHotel(roomsFile, clock, out, "PayFast");
    }


}
