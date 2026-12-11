package hotelhub;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import hotelhub.model.DoubleRoomFactory;
import hotelhub.model.Guest;
import hotelhub.model.InMemoryBookingRepository;
import hotelhub.model.InMemoryRoomRepository;
import hotelhub.model.RoomFactory;
import hotelhub.model.RoomLoader;
import hotelhub.model.SingleRoomFactory;
import hotelhub.model.SuiteRoomFactory;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentGateway;
import hotelhub.pricing.GoldRefundPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RefundPolicy;
import hotelhub.pricing.RoomCharge;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.StandardRefundPolicy;
import hotelhub.service.AuditLog;
import hotelhub.service.BookingEvents;
import hotelhub.service.BookingService;
import hotelhub.service.CommandHistory;
import hotelhub.service.EmailListener;
import hotelhub.service.Housekeeping;
import hotelhub.service.PaymentService;
import hotelhub.service.ReportService;
import hotelhub.service.SmsListener;
import hotelhub.ui.AcceptanceScenarios;
import hotelhub.ui.ConsoleMenu;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Path roomsFile = Path.of(System.getProperty("hotelhub.rooms", "rooms.txt"));
        String provider = System.getProperty("hotelhub.provider", "PayFast");
        AcceptanceScenarios scenarios = new AcceptanceScenarios(roomsFile, System.out);
        if (args.length == 1 && args[0].equals("--acceptance")) {
            if (!scenarios.run()) {
                System.exit(1);
            }
            return;
        }
        Hotel hotel = createHotel(roomsFile, Clock.systemDefaultZone(), System.out, provider);
        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleMenu menu = new ConsoleMenu(hotel, scanner, System.out, scenarios);
            menu.run();
        }
    }

    public static Hotel createHotel(Path roomsFile, Clock clock, PrintStream out, String provider) {
        InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        Map<String, RoomFactory> roomFactories = Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory());
        RoomLoader loader = new RoomLoader(roomFactories);
        try {
            loader.load(roomsFile, rooms);
        } catch (IOException error) {
            throw new IllegalStateException("Unable to load rooms from " + roomsFile.toAbsolutePath(), error);
        }
        PricingService pricing = new PricingService(new RoomCharge(), new StandardPricingPolicy());
        PaymentGateway payFast = new PayFastAdapter(new PayFastClient(), "demo-merchant-key");
        PaymentGateway globalPay = new GlobalPayAdapter(new GlobalPayGateway(), "demo-api-token");
        Map<String, PaymentGateway> gateways = Map.of("PayFast", payFast, "GlobalPay", globalPay);
        PaymentService payments = new PaymentService(gateways, provider);
        AuditLog audit = new AuditLog();
        Housekeeping housekeeping = new Housekeeping();
        EmailListener email = new EmailListener(out);
        SmsListener sms = new SmsListener(out);
        BookingEvents events = new BookingEvents(List.of(email, sms, housekeeping, audit));
        RefundPolicy standard = new StandardRefundPolicy();
        Map<String, RefundPolicy> refundPolicies = Map.of(
                Guest.REGULAR, standard, Guest.SILVER, standard, Guest.GOLD, new GoldRefundPolicy());
        BookingService bookingService = new BookingService(
                rooms, bookings, pricing, payments, refundPolicies, events, housekeeping, clock);
        ReportService reports = new ReportService(bookings, rooms);
        CommandHistory commands = new CommandHistory(audit);
        return new Hotel(rooms, bookingService, pricing, payments, housekeeping,
                reports, commands, audit, email, sms);
    }
}
