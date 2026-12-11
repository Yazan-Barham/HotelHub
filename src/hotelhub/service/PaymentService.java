package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.DomainException;
import hotelhub.model.Money;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentReceipt;
import java.util.Map;

public final class PaymentService {
    private final Map<String, PaymentGateway> providers;
    private PaymentGateway active;

    public PaymentService(Map<String, PaymentGateway> providers, String initialProvider) {
        this.providers = Map.copyOf(providers);
        use(initialProvider);
    }

    public void use(String provider) {
        PaymentGateway selected = providers.get(provider);
        if (selected == null) throw new DomainException("Unknown payment provider: " + provider);
        active = selected;
    }

    public String activeName() { return active.name(); }

    public PaymentReceipt charge(Booking booking) {
        return active.charge(booking.total(), "Booking-" + booking.id());
    }

    public void refund(PaymentReceipt original, Money amount) {
        original.gateway().refund(original, amount);
    }
}
