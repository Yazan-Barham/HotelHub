package hotelhub.model;

public final class SingleRoomFactory extends RoomFactory {
    @Override protected Room create(int number, String status) {
        return new SingleRoom(number, status);
    }
}
