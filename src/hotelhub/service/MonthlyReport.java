package hotelhub.service;

import hotelhub.model.Money;
import java.math.BigDecimal;
import java.time.YearMonth;

public final class MonthlyReport {
    private final YearMonth month;
    private final long bookedNights;
    private final long capacity;
    private final BigDecimal occupancyPercent;
    private final Money revenue;

    public MonthlyReport(YearMonth month, long bookedNights, long capacity,
                  BigDecimal occupancyPercent, Money revenue) {
        this.month = month;
        this.bookedNights = bookedNights;
        this.capacity = capacity;
        this.occupancyPercent = occupancyPercent;
        this.revenue = revenue;
    }

    public YearMonth month() {
        return month;
    }

    public long bookedNights() {
        return bookedNights;
    }

    public long capacity() {
        return capacity;
    }

    public BigDecimal occupancyPercent() {
        return occupancyPercent;
    }

    public Money revenue() {
        return revenue;
    }

    @Override public String toString() {
        return "Month: " + month + System.lineSeparator()
                + "Booked room-nights: " + bookedNights + "/" + capacity + System.lineSeparator()
                + "Occupancy: " + occupancyPercent + "%" + System.lineSeparator()
                + "Revenue: USD " + revenue;
    }
}
