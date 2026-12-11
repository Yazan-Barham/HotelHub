package hotelhub.service;

import java.io.PrintStream;

public final class EmailListener implements BookingListener {
    private final PrintStream output;
    private int sent;

    public EmailListener(PrintStream output) { this.output = output; }
    public int sent() { return sent; }

    @Override public void onBookingEvent(BookingEvent event) {
        sent++;
        output.println("[EMAIL] " + event.booking().guest().email() + " " + event.summary());
    }
}
