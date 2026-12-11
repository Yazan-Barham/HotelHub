package hotelhub.service;

public final class CheckInCommand extends BookingCommand {
    public CheckInCommand(BookingService service, int id) { super(service, id); }
    @Override public void execute() { change = service.checkIn(id); }
    @Override public void undo() { service.undoCheckIn(change); }
    @Override public String description() { return "check in booking #" + id; }
}
