package hotelhub.ui;

import hotelhub.Hotel;
import hotelhub.model.Booking;
import hotelhub.model.BookingExtras;
import hotelhub.model.DateRange;
import hotelhub.model.DomainException;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.Room;
import hotelhub.pricing.RamadanPricingPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.service.BookingRequest;
import hotelhub.service.CancelBookingCommand;
import hotelhub.service.CheckInCommand;
import hotelhub.service.CheckOutCommand;
import hotelhub.service.CleaningTask;
import hotelhub.service.CreateBookingCommand;
import hotelhub.service.MonthlyReport;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public final class ConsoleMenu {
    private static final String RECEPTION_OPTIONS =
            "1 Rooms | 2 Create | 3 Pay | 4 Check in | 5 Check out | 6 Cancel"
                    + " | 7 No-show | 8 Undo | 9 Redo | 10 Bookings | 0 Back";
    private static final String HOUSEKEEPING_OPTIONS =
            "1 List cleaning tasks | 2 Clean room | 0 Back";
    private static final String MANAGER_OPTIONS =
            "1 Pricing policy | 2 Payment provider | 3 MonthlyReport | 4 Audit log | 0 Back";

    private final Hotel hotel;
    private final Scanner input;
    private final PrintStream output;
    private final AcceptanceScenarios scenarios;

    public ConsoleMenu(Hotel hotel, Scanner input, PrintStream output, AcceptanceScenarios scenarios) {
        this.hotel = hotel;
        this.input = input;
        this.output = output;
        this.scenarios = scenarios;
    }

    public void run() {
        while (true) {
            String role = read("\n1 Receptionist | 2 Housekeeping | 3 Manager | 4 Acceptance scenarios | 0 Exit");
            switch (role) {
                case "0":
                    return;
                case "1":
                    menu(role, RECEPTION_OPTIONS);
                    break;
                case "2":
                    menu(role, HOUSEKEEPING_OPTIONS);
                    break;
                case "3":
                    menu(role, MANAGER_OPTIONS);
                    break;
                case "4":
                    scenarios.run();
                    break;
                default:
                    output.println("Unknown menu option.");
            }
        }
    }

    private void menu(String role, String options) {
        while (true) {
            String choice = read(options);
            if (choice.equals("0")) {
                return;
            }

            try {
                switch (role) {
                    case "1":
                        reception(choice);
                        break;
                    case "2":
                        housekeeping(choice);
                        break;
                    case "3":
                        manager(choice);
                        break;
                    default:
                        output.println("Unknown menu option.");
                }
            } catch (DomainException | IllegalArgumentException | DateTimeParseException | IOException error) {
                output.println("Error: " + error.getMessage());
            }
        }
    }

    private void reception(String choice) {
        switch (choice) {
            case "1":
                for (Room room : hotel.rooms().all()) {
                    output.println(room.number() + " " + room.getClass().getSimpleName() + " " + room.status());
                }
                break;
            case "2":
                create();
                break;
            case "3":
                hotel.bookings().pay(id());
                break;
            case "4":
                hotel.commands().execute(new CheckInCommand(hotel.bookings(), id()));
                break;
            case "5":
                hotel.commands().execute(new CheckOutCommand(hotel.bookings(), id()));
                break;
            case "6":
                cancel();
                break;
            case "7":
                hotel.bookings().noShow(id());
                break;
            case "8":
                hotel.commands().undo();
                break;
            case "9":
                hotel.commands().redo();
                break;
            case "10":
                for (Booking booking : hotel.bookings().all()) {
                    printBooking(booking);
                }
                break;
            default:
                output.println("Unknown menu option.");
        }
    }

    private void create() {
        String name = read("Guest name");
        Email email = new Email(read("Email"));
        String phone = read("Phone (optional)");
        String membershipName = read("REGULAR, SILVER or GOLD").toUpperCase(Locale.ROOT);
        Guest guest = new Guest(name, email, phone, membershipName);

        int room = Integer.parseInt(read("Room number"));
        LocalDate checkIn = LocalDate.parse(read("Check-in (YYYY-MM-DD)"));
        LocalDate checkOut = LocalDate.parse(read("Check-out (YYYY-MM-DD)"));
        DateRange dates = new DateRange(checkIn, checkOut);

        boolean extraBed = yes("Extra bed");
        boolean airportPickup = yes("Airport pickup");
        boolean lateCheckout = yes("Late checkout");
        BookingExtras extras = new BookingExtras(extraBed, airportPickup, lateCheckout, read("Special requests (optional)"));

        BookingRequest request = new BookingRequest(guest, room, dates, extras);
        CreateBookingCommand command = new CreateBookingCommand(hotel.bookings(), request);
        hotel.commands().execute(command);
        printBooking(command.booking());
    }

    private void cancel() {
        int bookingId = id();
        hotel.commands().execute(new CancelBookingCommand(hotel.bookings(), bookingId));
        for (Booking booking : hotel.bookings().all()) {
            if (booking.id() == bookingId) {
                output.println("Refund: USD " + booking.refund());
                return;
            }
        }
    }

    private void housekeeping(String choice) {
        switch (choice) {
            case "1":
                for (CleaningTask task : hotel.housekeeping().all()) {
                    String status = "PENDING";
                    if (task.completed()) {
                        status = "CLEANED";
                    }
                    output.printf("Booking #%d, room %d, %s%n", task.bookingId(), task.roomNumber(), status);
                }
                break;
            case "2":
                hotel.housekeeping().clean(id());
                output.println("Room cleaned.");
                break;
            default:
                output.println("Unknown menu option.");
        }
    }

    private void manager(String choice) throws IOException {
        switch (choice) {
            case "1":
                String policy = read("1 Standard | 2 Ramadan Offer");
                if (policy.equals("1")) {
                    hotel.pricing().use(new StandardPricingPolicy());
                } else if (policy.equals("2")) {
                    hotel.pricing().use(new RamadanPricingPolicy());
                } else {
                    throw new DomainException("Unknown pricing policy.");
                }
                output.println("Pricing policy updated.");
                break;
            case "2":
                hotel.payments().use(read("PayFast or GlobalPay"));
                output.println("Provider: " + hotel.payments().activeName());
                break;
            case "3":
                YearMonth month = YearMonth.parse(read("Month (YYYY-MM)"));
                MonthlyReport report = hotel.reports().monthly(month);
                output.println(report);
                Path file = Path.of("report-" + month + ".txt");
                hotel.reports().export(report, file);
                output.println("Exported to " + file.toAbsolutePath());
                break;
            case "4":
                for (String entry : hotel.audit().entries()) {
                    output.println(entry);
                }
                break;
            default:
                output.println("Unknown menu option.");
        }
    }

    private void printBooking(Booking booking) {
        output.printf("#%d %s room %d %s to %s %s USD %s%n",
                booking.id(), booking.guest().name(), booking.room().number(), booking.dates().checkIn(),
                booking.dates().checkOut(), booking.state().name(), booking.total());
        if (!booking.extras().requests().isBlank()) {
            output.println("Special requests: " + booking.extras().requests());
        }
    }

    private int id() {
        return Integer.parseInt(read("Booking ID"));
    }

    private boolean yes(String question) {
        String answer = read(question + " (y/n)");
        if (answer.equalsIgnoreCase("y")) {
            return true;
        }
        if (answer.equalsIgnoreCase("n")) {
            return false;
        }
        throw new DomainException("Enter y or n.");
    }

    private String read(String prompt) {
        output.print(prompt + " > ");
        if (!input.hasNextLine()) {
            return "0";
        }
        return input.nextLine().strip();
    }
}
