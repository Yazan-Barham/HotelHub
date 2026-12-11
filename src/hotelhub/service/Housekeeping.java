package hotelhub.service;

import hotelhub.model.DomainException;
import hotelhub.model.Room;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Housekeeping implements BookingListener {
    private final Map<Integer, CleaningTask> tasks = new LinkedHashMap<>();

    @Override public void onBookingEvent(BookingEvent event) {
        if (BookingEvents.CHECKED_OUT.equals(event.kind())) {
            Room room = event.booking().room();
            int id = event.booking().id();
            tasks.put(id, new CleaningTask(id, room, false));
        }
    }

    public List<CleaningTask> all() {
        return List.copyOf(tasks.values());
    }

    public void clean(int bookingId) {
        CleaningTask task = unfinished(bookingId);
        if (!Room.DIRTY.equals(task.room().status())) {
            throw new DomainException("Room is no longer dirty.");
        }
        task.room().setStatus(Room.AVAILABLE);
        tasks.put(bookingId, new CleaningTask(bookingId, task.room(), true));
    }

    public void removeUnfinished(int bookingId) {
        unfinished(bookingId);
        tasks.remove(bookingId);
    }

    private CleaningTask unfinished(int bookingId) {
        CleaningTask task = tasks.get(bookingId);
        if (task == null || task.completed()) {
            throw new DomainException("No unfinished housekeeping task for booking " + bookingId);
        }
        return task;
    }
}
