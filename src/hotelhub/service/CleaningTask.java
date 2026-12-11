package hotelhub.service;

import hotelhub.model.Room;

public final class CleaningTask {
    private final int bookingId;
    private final Room room;
    private final boolean completed;

    CleaningTask(int bookingId, Room room, boolean completed) {
        this.bookingId = bookingId;
        this.room = room;
        this.completed = completed;
    }

    public int bookingId() {
        return bookingId;
    }

    public int roomNumber() {
        return room.number();
    }

    Room room() {
        return room;
    }

    public boolean completed() {
        return completed;
    }
}
