package hotelhub.ui;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.Instant;
import java.time.ZoneId;

final class ScenarioClock extends Clock {
    static Clock fixedOn(String date) {
        Instant instant = LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant();
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    private Clock current = fixedOn("2026-03-10");

    void setDate(String date) {
        current = fixedOn(date);
    }

    @Override
    public ZoneId getZone() {
        return current.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return current.withZone(zone);
    }

    @Override
    public Instant instant() {
        return current.instant();
    }
}
