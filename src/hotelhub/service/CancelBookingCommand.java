package hotelhub.service;

public final class CancelBookingCommand extends BookingCommand {
    public CancelBookingCommand(BookingService service, int id) { super(service, id); }
    @Override public void execute() { change = service.cancel(id); }
    @Override public void undo() { service.undoCancel(change); }
    @Override public String description() { return "cancel booking #" + id; }
}
