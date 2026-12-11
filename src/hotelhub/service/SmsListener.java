package hotelhub.service;

import java.io.PrintStream;

public final class SmsListener implements BookingListener {
    private final PrintStream output;
    private int sent;

    public SmsListener(PrintStream output) { this.output = output; }
    public int sent() { return sent; }

    @Override public void onBookingEvent(BookingEvent event) {
        String phone = event.booking().guest().phone();
        if (!phone.isEmpty()) {
            sent++;
            output.println("[SMS] " + phone + " " + event.summary());
        }
    }
}
