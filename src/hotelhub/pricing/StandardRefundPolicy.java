package hotelhub.pricing;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class StandardRefundPolicy implements RefundPolicy {
    @Override public Money calculate(Booking booking, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, booking.dates().checkIn());
        if (days >= 7) return booking.total();
        if (days >= 2) return booking.total().multiply(new BigDecimal("0.50"));
        return Money.ZERO;
    }
}
