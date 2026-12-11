package hotelhub.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {
    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new DomainException("Check-out must be after check-in.");
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate checkIn() {
        return checkIn;
    }

    public LocalDate checkOut() {
        return checkOut;
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        // A guest can arrive on the day the previous guest checks out.
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    public long nightsIn(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.plusMonths(1).atDay(1);

        if (checkIn.isAfter(start)) {
            start = checkIn;
        }
        if (checkOut.isBefore(end)) {
            end = checkOut;
        }

        return Math.max(0, ChronoUnit.DAYS.between(start, end));
    }

    @Override
    public boolean equals(Object other) {
        if (other == null || other.getClass() != DateRange.class) {
            return false;
        }
        DateRange range = (DateRange) other;
        return checkIn.equals(range.checkIn) && checkOut.equals(range.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return "DateRange[checkIn=" + checkIn + ", checkOut=" + checkOut + "]";
    }
}
