package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.BookingRepository;
import hotelhub.model.Money;
import hotelhub.model.RoomRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;

public final class ReportService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public ReportService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    public MonthlyReport monthly(YearMonth month) {
        long capacity = (long) rooms.all().size() * month.lengthOfMonth();
        long nights = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (Booking booking : bookings.all()) {
            if (booking.state().blocksDates()) nights += booking.dates().nightsIn(month);
            if (booking.state().countsRevenue() && YearMonth.from(booking.dates().checkIn()).equals(month)) {
                revenue = revenue.add(booking.total().amount());
            }
            if (booking.refundedOn() != null && YearMonth.from(booking.refundedOn()).equals(month)) {
                revenue = revenue.subtract(booking.refund().amount());
            }
        }
        BigDecimal percentage = BigDecimal.ZERO.setScale(2);
        if (capacity > 0) {
            BigDecimal occupied = BigDecimal.valueOf(nights).multiply(BigDecimal.valueOf(100));
            percentage = occupied.divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP);
        }
        return new MonthlyReport(month, nights, capacity, percentage, new Money(revenue));
    }

    public void export(MonthlyReport report, Path file) throws IOException {
        Files.writeString(file, report + System.lineSeparator());
    }
}
