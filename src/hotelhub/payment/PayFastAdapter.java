package hotelhub.payment;

import com.thirdparty.PayFastClient;
import hotelhub.model.Money;

public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = client;
        this.merchantKey = merchantKey;
    }

    @Override public String name() { return "PayFast"; }

    @Override public PaymentReceipt charge(Money amount, String reference) {
        int result = client.makeTxn(merchantKey, cents(amount), "USD");
        if (result == 451) throw new PaymentDeclinedException("PayFast declined: amount exceeds its payment limit.");
        if (result != 0) throw new PaymentDeclinedException("PayFast declined the payment.");
        return new PaymentReceipt(this, reference);
    }

    @Override public void refund(PaymentReceipt receipt, Money amount) {
        if (client.reverseTxn(merchantKey, cents(amount)) != 0) {
            throw new PaymentDeclinedException("PayFast declined the refund.");
        }
    }

    private long cents(Money amount) {
        try {
            return amount.amount().movePointRight(2).longValueExact();
        } catch (ArithmeticException error) {
            throw new PaymentDeclinedException("PayFast declined: amount cannot be processed in cents.");
        }
    }
}
