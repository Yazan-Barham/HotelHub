package hotelhub.pricing;

import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import java.math.BigDecimal;
import java.time.Month;
import java.util.Map;

public final class StandardPricingPolicy implements PricingPolicy {
    private final Map<String, BigDecimal> membershipDiscounts = Map.of(
            Guest.REGULAR, BigDecimal.ONE,
            Guest.SILVER, new BigDecimal("0.95"),
            Guest.GOLD, new BigDecimal("0.90"));

    @Override public BigDecimal adjust(BigDecimal subtotal, String membership, DateRange dates) {
        Month month = dates.checkIn().getMonth();
        BigDecimal adjusted = subtotal;
        if (month == Month.JULY || month == Month.AUGUST) {
            adjusted = adjusted.multiply(new BigDecimal("1.20"));
        }
        if (dates.nights() >= 7) {
            adjusted = adjusted.multiply(new BigDecimal("0.90"));
        }
        return adjusted.multiply(membershipDiscounts.get(membership));
    }
}
