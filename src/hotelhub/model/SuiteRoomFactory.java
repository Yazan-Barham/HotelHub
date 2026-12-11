package hotelhub.model;

public final class SuiteRoomFactory extends RoomFactory {
    @Override protected Room create(int number, String status) {
        return new SuiteRoom(number, status);
    }
}
