package hotelhub.pricing;

import hotelhub.model.DateRange;
import java.math.BigDecimal;

public interface PricingPolicy {
    BigDecimal adjust(BigDecimal subtotal, String membership, DateRange dates);

}
