package hotelhub.payment;

import hotelhub.model.Money;

public interface PaymentGateway {
    String name();
    PaymentReceipt charge(Money amount, String reference);
    void refund(PaymentReceipt receipt, Money amount);

}
