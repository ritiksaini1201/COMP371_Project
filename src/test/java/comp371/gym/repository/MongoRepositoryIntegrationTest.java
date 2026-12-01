package comp371.gym.repository;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;
import comp371.gym.repository.mongo.MongoBookingRepository;
import comp371.gym.repository.mongo.MongoConnection;
import comp371.gym.repository.mongo.MongoFitnessClassRepository;
import comp371.gym.repository.mongo.MongoMemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// checks that data saved in MongoDB comes back the same, including a status change
// it uses a separate database called gym_booking_test, so the real data is never touched
// when MONGODB_URI is not set the test is skipped, so the other tests still run without a database
class MongoRepositoryIntegrationTest {

    private MongoConnection connection;

    @BeforeEach
    void setUp() {
        String uri = System.getenv("MONGODB_URI");
        assumeTrue(uri != null && !uri.isBlank(), "MONGODB_URI is not set, so the MongoDB test is skipped.");
        connection = new MongoConnection(uri, "gym_booking_test");
        connection.dropDatabase();
    }

    // the test database is deleted again after every test
    @AfterEach
    void tearDown() {
        if (connection != null) {
            connection.dropDatabase();
            connection.close();
        }
    }

    // FR-9, a member, a class and a booking come back with the same values
    @Test
    void memberClassAndBookingComeBackTheSame() {
        MemberRepository members = new MongoMemberRepository(connection.getDatabase());
        FitnessClassRepository classes = new MongoFitnessClassRepository(connection.getDatabase());
        BookingRepository bookings = new MongoBookingRepository(connection.getDatabase());

        LocalDateTime start = LocalDateTime.of(2027, 1, 15, 18, 0);
        members.save(new Member("M-001", "Ritik Saini", "r@ufv.ca", Member.ACTIVE, LocalDate.of(2027, 4, 30)));
        classes.save(new FitnessClass("C-001", "Yoga", "Priya", start, 20, FitnessClass.SCHEDULED));
        bookings.save(new Booking("B-0001", "M-001", "C-001", start.minusDays(2), Booking.CONFIRMED));

        assertEquals("Ritik Saini", members.findById("M-001").get().getName());
        assertEquals(LocalDate.of(2027, 4, 30), members.findById("M-001").get().getExpiryDate());
        assertEquals(start, classes.findById("C-001").get().getStartTime());
        assertEquals(1, bookings.findByMember("M-001").size());
        assertEquals(1, bookings.findByClass("C-001").size());
        assertTrue(members.findById("M-099").isEmpty());
    }

    // FR-9, saving the same id again replaces the stored document and does not add a second one
    @Test
    void savingAgainReplacesTheStoredDocument() {
        BookingRepository bookings = new MongoBookingRepository(connection.getDatabase());
        Booking booking = new Booking("B-0001", "M-001", "C-001", LocalDateTime.of(2027, 1, 13, 9, 0), Booking.CONFIRMED);
        bookings.save(booking);

        booking.cancel();
        bookings.save(booking);

        assertEquals(1, bookings.findAll().size());
        assertEquals(Booking.CANCELLED, bookings.findById("B-0001").get().getStatus());
    }
}
