package comp371.gym.repository;

import comp371.gym.domain.Booking;

import java.util.List;
import java.util.Optional;

// the storage methods that the services need for bookings
// findByMember and findByClass are here because the services always ask for
// the bookings of one member (history) or the bookings of one class (rules and roster)
public interface BookingRepository {

    // saves a new booking, or replaces the stored booking that has the same id
    void save(Booking booking);

    // Optional.empty() means that no booking has this id
    Optional<Booking> findById(String bookingId);

    // every booking of one member, including the cancelled ones
    List<Booking> findByMember(String memberId);

    // every booking of one class, including the cancelled ones
    List<Booking> findByClass(String classId);

    List<Booking> findAll();
}
