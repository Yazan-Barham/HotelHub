package hotelhub.pricing;

import hotelhub.model.DateRange;
import java.math.BigDecimal;

public final class RamadanPricingPolicy implements PricingPolicy {
    @Override public BigDecimal adjust(BigDecimal subtotal, String membership, DateRange dates) {
        return subtotal.multiply(new BigDecimal("0.85"));
    }
}
