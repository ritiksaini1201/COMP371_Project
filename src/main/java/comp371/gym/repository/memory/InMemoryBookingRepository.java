package comp371.gym.repository.memory;

import comp371.gym.domain.Booking;
import comp371.gym.repository.BookingRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// in-memory version of BookingRepository
// it is used by the tests and by the --memory option, so no database is needed
// a LinkedHashMap is used so findAll returns the objects in the order they were saved
public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    // map.put replaces the old object when the id already exists
    // this matches the replaceOne with upsert in the MongoDB version
    @Override
    public void save(Booking booking) {
        bookings.put(booking.getBookingId(), booking);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findByMember(String memberId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getMemberId().equals(memberId)) {
                result.add(booking);
            }
        }
        return result;
    }

    @Override
    public List<Booking> findByClass(String classId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getClassId().equals(classId)) {
                result.add(booking);
            }
        }
        return result;
    }

    // a copy of the values is returned so nothing outside can change the real map
    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(bookings.values());
    }
}
