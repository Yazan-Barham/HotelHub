package hotelhub.payment;

public final class PaymentReceipt {
    private final PaymentGateway gateway;
    private final String transactionId;

    public PaymentReceipt(PaymentGateway gateway, String transactionId) {
        this.gateway = gateway;
        this.transactionId = transactionId;
    }

    public PaymentGateway gateway() {
        return gateway;
    }

    public String transactionId() {
        return transactionId;
    }
}
