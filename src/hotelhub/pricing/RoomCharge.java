package hotelhub.pricing;

import hotelhub.model.Room;
import java.math.BigDecimal;

public final class RoomCharge implements PriceCalculator {
    @Override public BigDecimal subtotal(Room room, long nights) {
        return room.calculateRoomCharge(nights);
    }
}
