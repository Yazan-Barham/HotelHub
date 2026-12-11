package hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import hotelhub.model.Money;

public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway gateway;
    private final String token;

    public GlobalPayAdapter(GlobalPayGateway gateway, String token) {
        this.gateway = gateway;
        this.token = token;
    }

    @Override public String name() { return "GlobalPay"; }

    @Override public PaymentReceipt charge(Money amount, String reference) {
        try {
            return new PaymentReceipt(this, gateway.charge(token, amount.amount(), "USD", reference));
        } catch (GlobalPayException error) {
            String reason = "invalid payment amount.";
            if (error.getMessage().contains("over limit")) {
                reason = "amount exceeds its payment limit.";
            }
            throw new PaymentDeclinedException("GlobalPay declined: " + reason);
        }
    }

    @Override public void refund(PaymentReceipt receipt, Money amount) {
        try {
            gateway.refund(token, receipt.transactionId(), amount.amount());
        } catch (GlobalPayException error) {
            throw new PaymentDeclinedException("GlobalPay declined the refund.");
        }
    }
}
