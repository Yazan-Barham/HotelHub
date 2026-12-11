package hotelhub.model;

import java.util.List;

public interface BookingRepository {
    void add(Booking booking);
    Booking get(int id);
    void remove(int id);
    List<Booking> all();
}
