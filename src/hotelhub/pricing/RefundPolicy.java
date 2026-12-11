package hotelhub.pricing;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import java.time.LocalDate;

public interface RefundPolicy {
    Money calculate(Booking booking, LocalDate today);

}
