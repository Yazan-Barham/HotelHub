package hotelhub.model;

import java.util.List;

public interface RoomRepository {
    void add(Room room);
    Room get(int number);
    List<Room> all();
}
