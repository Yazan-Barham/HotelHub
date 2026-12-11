package hotelhub.service;

import java.util.ArrayList;
import java.util.List;

public final class AuditLog implements BookingListener {
    private final List<String> entries = new ArrayList<>();

    @Override public void onBookingEvent(BookingEvent event) { addEntry(event.summary()); }
    public void addEntry(String entry) { entries.add(entry); }
    public List<String> entries() { return List.copyOf(entries); }
}
