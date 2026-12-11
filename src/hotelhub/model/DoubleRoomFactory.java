package hotelhub.model;

public final class DoubleRoomFactory extends RoomFactory {
    @Override protected Room create(int number, String status) {
        return new DoubleRoom(number, status);
    }
}
