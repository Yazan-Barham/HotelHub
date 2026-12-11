package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.BookingState;

public final class CreateBookingCommand implements Command {
    private final BookingService service;
    private final BookingRequest request;
    private Booking booking;
    private BookingState createdState;

    public CreateBookingCommand(BookingService service, BookingRequest request) {
        this.service = service;
        this.request = request;
    }

    @Override public void execute() {
        if (booking == null) {
            booking = service.create(request);
        } else {
            booking = service.restoreCreated(booking);
        }
        createdState = booking.state();
    }

    @Override public void undo() { service.undoCreate(booking, createdState); }
    @Override public String description() { return "create booking #" + booking.id(); }
    public Booking booking() { return booking; }
}
