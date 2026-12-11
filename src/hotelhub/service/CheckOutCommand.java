package hotelhub.service;

public final class CheckOutCommand extends BookingCommand {
    public CheckOutCommand(BookingService service, int id) { super(service, id); }
    @Override public void execute() { change = service.checkOut(id); }
    @Override public void undo() { service.undoCheckOut(change); }
    @Override public String description() { return "check out booking #" + id; }
}
