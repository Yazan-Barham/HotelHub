package hotelhub.model;

import java.util.Objects;

public final class BookingExtras {
    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String requests;

    public BookingExtras(boolean extraBed, boolean airportPickup, boolean lateCheckout, String requests) {
        requests = Objects.requireNonNullElse(requests, "");
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.requests = requests;
    }

    public boolean extraBed() {
        return extraBed;
    }

    public boolean airportPickup() {
        return airportPickup;
    }

    public boolean lateCheckout() {
        return lateCheckout;
    }

    public String requests() {
        return requests;
    }

    public static final BookingExtras NONE = new BookingExtras(false, false, false, "");
}
