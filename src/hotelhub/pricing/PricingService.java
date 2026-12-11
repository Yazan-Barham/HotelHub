package hotelhub.pricing;

import hotelhub.model.BookingExtras;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.Room;
import java.math.BigDecimal;
import java.util.Objects;

public final class PricingService {
    private static final BigDecimal VAT = new BigDecimal("1.16");
    private final PriceCalculator baseCalculator;
    private PricingPolicy activePolicy;

    public PricingService(PriceCalculator baseCalculator, PricingPolicy initialPolicy) {
        this.baseCalculator = baseCalculator;
        use(initialPolicy);
    }

    public void use(PricingPolicy policy) {
        this.activePolicy = Objects.requireNonNull(policy);
    }

    public Money quote(Room room, DateRange dates, Guest guest, BookingExtras extras) {
        PriceCalculator calculator = baseCalculator;
        if (extras.extraBed()) {
            calculator = new ExtraBedDecorator(calculator);
        }
        if (extras.airportPickup()) {
            calculator = new AirportPickupDecorator(calculator);
        }
        if (extras.lateCheckout()) {
            calculator = new LateCheckoutDecorator(calculator);
        }
        BigDecimal subtotal = calculator.subtotal(room, dates.nights());
        BigDecimal adjustedPrice = activePolicy.adjust(subtotal, guest.membership(), dates);
        BigDecimal totalWithTax = adjustedPrice.multiply(VAT);
        return new Money(totalWithTax);
    }
}
