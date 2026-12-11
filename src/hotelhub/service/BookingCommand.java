package hotelhub.service;

public abstract class BookingCommand implements Command {
    protected final BookingService service;
    protected final int id;
    protected BookingChange change;

    protected BookingCommand(BookingService service, int id) {
        this.service = service;
        this.id = id;
    }
}
