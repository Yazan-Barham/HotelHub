package hotelhub.payment;

import hotelhub.model.DomainException;

public final class PaymentDeclinedException extends DomainException {
    public PaymentDeclinedException(String message) { super(message); }
}
