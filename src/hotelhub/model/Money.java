package hotelhub.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    private final BigDecimal amount;

    public Money(BigDecimal amount) {
        amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.amount = amount;
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public boolean equals(Object other) {
        if (other == null || other.getClass() != Money.class) {
            return false;
        }
        Money value = (Money) other;
        return amount.equals(value.amount);
    }

    @Override
    public int hashCode() {
        return amount.hashCode();
    }

    public static final Money ZERO = new Money(BigDecimal.ZERO);



    public Money multiply(BigDecimal factor) {
        return new Money(amount.multiply(factor));
    }

    public boolean positive() {
        return amount.signum() > 0;
    }

    @Override public String toString() {
        return amount.toPlainString();
    }
}
