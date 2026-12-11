package hotelhub.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();

    @Override public void add(Room room) {
        if (rooms.putIfAbsent(room.number(), room) != null) {
            throw new DomainException("Duplicate room " + room.number());
        }
    }

    @Override public Room get(int number) {
        Room room = rooms.get(number);
        if (room == null) throw new DomainException("Unknown room " + number);
        return room;
    }

    @Override public List<Room> all() { return List.copyOf(rooms.values()); }
}
