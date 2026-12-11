package hotelhub.model;

public abstract class RoomFactory {
    protected abstract Room create(int number, String status);

}
