package hotelhub.model;

import java.math.BigDecimal;

public final class SuiteRoom extends Room {
    public SuiteRoom(int number, String status) { super(number, status); }

    @Override public BigDecimal calculateRoomCharge(long nights) {
        return new BigDecimal("180").multiply(BigDecimal.valueOf(nights))
                .add(new BigDecimal("25"));
    }
}
