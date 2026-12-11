package hotelhub.pricing;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import java.time.LocalDate;

public final class GoldRefundPolicy implements RefundPolicy {
    @Override public Money calculate(Booking booking, LocalDate today) {
        return booking.total();
    }
}
