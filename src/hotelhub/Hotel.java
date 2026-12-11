package hotelhub;

import hotelhub.model.RoomRepository;
import hotelhub.pricing.PricingService;
import hotelhub.service.AuditLog;
import hotelhub.service.BookingService;
import hotelhub.service.CommandHistory;
import hotelhub.service.EmailListener;
import hotelhub.service.Housekeeping;
import hotelhub.service.PaymentService;
import hotelhub.service.ReportService;
import hotelhub.service.SmsListener;

public final class Hotel {
    private final RoomRepository rooms;
    private final BookingService bookings;
    private final PricingService pricing;
    private final PaymentService payments;
    private final Housekeeping housekeeping;
    private final ReportService reports;
    private final CommandHistory commands;
    private final AuditLog audit;
    private final EmailListener email;
    private final SmsListener sms;

    public Hotel(RoomRepository rooms, BookingService bookings, PricingService pricing,
                 PaymentService payments, Housekeeping housekeeping, ReportService reports,
                 CommandHistory commands, AuditLog audit, EmailListener email,
                 SmsListener sms) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.pricing = pricing;
        this.payments = payments;
        this.housekeeping = housekeeping;
        this.reports = reports;
        this.commands = commands;
        this.audit = audit;
        this.email = email;
        this.sms = sms;
    }

    public RoomRepository rooms() {
        return rooms;
    }

    public BookingService bookings() {
        return bookings;
    }

    public PricingService pricing() {
        return pricing;
    }

    public PaymentService payments() {
        return payments;
    }

    public Housekeeping housekeeping() {
        return housekeeping;
    }

    public ReportService reports() {
        return reports;
    }

    public CommandHistory commands() {
        return commands;
    }

    public AuditLog audit() {
        return audit;
    }

    public EmailListener email() {
        return email;
    }

    public SmsListener sms() {
        return sms;
    }
}
