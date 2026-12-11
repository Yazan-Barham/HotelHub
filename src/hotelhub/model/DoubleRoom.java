package hotelhub.model;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {
    public DoubleRoom(int number, String status) { super(number, status); }

    @Override public BigDecimal calculateRoomCharge(long nights) {
        return new BigDecimal("90").multiply(BigDecimal.valueOf(nights));
    }
}
