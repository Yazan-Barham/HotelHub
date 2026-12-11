package hotelhub.model;

import java.math.BigDecimal;
import java.util.List;

public abstract class Room {
    public static final String AVAILABLE = "AVAILABLE";
    public static final String OCCUPIED = "OCCUPIED";
    public static final String DIRTY = "DIRTY";
    public static final String MAINTENANCE = "MAINTENANCE";

    private static final List<String> STATUSES = List.of(AVAILABLE, OCCUPIED, DIRTY, MAINTENANCE);

    private final int number;
    private String status;

    protected Room(int number, String status) {
        if (number <= 0) {
            throw new DomainException("Room number must be positive.");
        }
        this.number = number;
        setStatus(status);
    }

    public int number() {
        return number;
    }

    public String status() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || !STATUSES.contains(status)) {
            throw new DomainException("Unknown room status: " + status);
        }
        this.status = status;
    }

    public abstract BigDecimal calculateRoomCharge(long nights);

}
