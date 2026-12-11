package hotelhub.model;

import java.math.BigDecimal;

public final class SingleRoom extends Room {
    public SingleRoom(int number, String status) { super(number, status); }

    @Override public BigDecimal calculateRoomCharge(long nights) {
        return new BigDecimal("50").multiply(BigDecimal.valueOf(nights));
    }
}
