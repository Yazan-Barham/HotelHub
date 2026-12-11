package hotelhub.pricing;

import hotelhub.model.Room;
import java.math.BigDecimal;

public final class ExtraBedDecorator implements PriceCalculator {
    private final PriceCalculator inner;

    public ExtraBedDecorator(PriceCalculator inner) {
        this.inner = inner;
    }

    public PriceCalculator inner() {
        return inner;
    }

    @Override public BigDecimal subtotal(Room room, long nights) {
        return inner.subtotal(room, nights)
                .add(new BigDecimal("15").multiply(BigDecimal.valueOf(nights)));
    }
}
