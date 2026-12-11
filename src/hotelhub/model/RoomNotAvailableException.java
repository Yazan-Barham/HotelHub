package hotelhub.model;

public final class RoomNotAvailableException extends DomainException {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}
