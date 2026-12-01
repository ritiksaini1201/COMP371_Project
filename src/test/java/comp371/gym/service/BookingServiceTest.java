package comp371.gym.service;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;
import comp371.gym.repository.BookingRepository;
import comp371.gym.repository.FitnessClassRepository;
import comp371.gym.repository.MemberRepository;
import comp371.gym.repository.memory.InMemoryBookingRepository;
import comp371.gym.repository.memory.InMemoryFitnessClassRepository;
import comp371.gym.repository.memory.InMemoryMemberRepository;
import comp371.gym.service.rules.BookingRule;
import comp371.gym.service.rules.CapacityRule;
import comp371.gym.service.rules.ClassOpenRule;
import comp371.gym.service.rules.NoDuplicateBookingRule;
import comp371.gym.service.rules.ValidMembershipRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// tests for F3 Book a class, F4 Cancel a booking and F6 View bookings and rosters
// they also test the Strategy pattern (the rules) and the Observer pattern (class cancelled)
// all repositories are in-memory, so no database is needed
class BookingServiceTest {

    private MemberRepository memberRepository;
    private FitnessClassRepository classRepository;
    private BookingRepository bookingRepository;
    private ClassService classService;
    private BookingService bookingService;
    private LocalDateTime tomorrow;

    // the data before every test
    //   M-001 and M-002 are active, M-003 is suspended, M-004 is expired, M-005 is active
    //   C-001 is a class tomorrow with only 2 spots
    @BeforeEach
    void setUp() {
        memberRepository = new InMemoryMemberRepository();
        classRepository = new InMemoryFitnessClassRepository();
        bookingRepository = new InMemoryBookingRepository();

        // the same four rules in the same order as in Main
        List<BookingRule> rules = new ArrayList<>();
        rules.add(new ValidMembershipRule());
        rules.add(new ClassOpenRule());
        rules.add(new NoDuplicateBookingRule());
        rules.add(new CapacityRule());

        classService = new ClassService(classRepository);
        bookingService = new BookingService(memberRepository, classRepository, bookingRepository, rules);
        classService.addCancelListener(bookingService);

        tomorrow = LocalDateTime.now().plusDays(1);
        LocalDate nextYear = LocalDate.now().plusYears(1);
        memberRepository.save(new Member("M-001", "Maya", "maya@ufv.ca", Member.ACTIVE, nextYear));
        memberRepository.save(new Member("M-002", "Sam", "sam@ufv.ca", Member.ACTIVE, nextYear));
        memberRepository.save(new Member("M-003", "Alex", "alex@ufv.ca", Member.SUSPENDED, nextYear));
        memberRepository.save(new Member("M-004", "Jordan", "jordan@ufv.ca", Member.ACTIVE, LocalDate.now().minusDays(5)));
        memberRepository.save(new Member("M-005", "Kim", "kim@ufv.ca", Member.ACTIVE, nextYear));
        classRepository.save(new FitnessClass("C-001", "Yoga", "Priya", tomorrow, 2, FitnessClass.SCHEDULED));
    }

    // F3 and FR-4, a valid member books an open class
    @Test
    void validMemberCanBookAnOpenClass() {
        Booking booking = bookingService.bookClass("M-001", "C-001");

        assertNotNull(booking);
        assertEquals("B-0001", booking.getBookingId());
        assertEquals(Booking.CONFIRMED, booking.getStatus());
        assertEquals(1, bookingRepository.findByClass("C-001").size());
    }

    // BR-1, a suspended membership is refused and nothing is saved
    @Test
    void suspendedMemberCannotBook() {
        assertNull(bookingService.bookClass("M-003", "C-001"));
        assertEquals(0, bookingRepository.findAll().size());
    }

    // BR-1, an expired membership is refused
    @Test
    void memberWithAnExpiredMembershipCannotBook() {
        assertNull(bookingService.bookClass("M-004", "C-001"));
        assertEquals(0, bookingRepository.findAll().size());
    }

    // BR-2, the same member cannot book the same class twice
    @Test
    void memberCannotBookTheSameClassTwice() {
        assertNotNull(bookingService.bookClass("M-001", "C-001"));

        assertNull(bookingService.bookClass("M-001", "C-001"));
        assertEquals(1, bookingRepository.findByClass("C-001").size());
    }

    // BR-3, a full class refuses the next booking
    @Test
    void fullClassRejectsTheNextBooking() {
        assertNotNull(bookingService.bookClass("M-001", "C-001"));
        assertNotNull(bookingService.bookClass("M-002", "C-001"));

        assertNull(bookingService.bookClass("M-005", "C-001"));
        assertEquals(0, bookingService.getRemainingSpots(classRepository.findById("C-001").get()));
    }

    // BR-3, staff lower the capacity below the number of bookings, the bookings stay and the class is full
    @Test
    void loweringTheCapacityBelowTheBookingsLeavesNoSpotsAndNoNewBookings() {
        assertNotNull(bookingService.bookClass("M-001", "C-001"));
        assertNotNull(bookingService.bookClass("M-002", "C-001"));

        assertTrue(classService.updateClass("C-001", "Yoga", "Priya", tomorrow, 1));

        assertEquals(0, bookingService.getRemainingSpots(classRepository.findById("C-001").get()));
        assertEquals(2, bookingService.getRoster("C-001").size());
        assertNull(bookingService.bookClass("M-005", "C-001"));
    }

    // BR-3, a cancelled class cannot be booked
    @Test
    void cannotBookACancelledClass() {
        classService.cancelClass("C-001");

        assertNull(bookingService.bookClass("M-001", "C-001"));
    }

    // BR-3, a class that has already started cannot be booked
    @Test
    void cannotBookAClassThatAlreadyStarted() {
        classRepository.save(new FitnessClass("C-002", "Old class", "Priya",
                LocalDateTime.now().minusHours(1), 10, FitnessClass.SCHEDULED));

        assertNull(bookingService.bookClass("M-001", "C-002"));
    }

    // an id that does not exist is refused
    @Test
    void unknownMemberOrClassIsRejected() {
        assertNull(bookingService.bookClass("M-099", "C-001"));
        assertNull(bookingService.bookClass("M-001", "C-099"));
    }

    // Strategy, a rule that is added to the list is used without changing BookingService
    // this test rule always says no
    @Test
    void anExtraRuleInTheListIsUsed() {
        BookingRule rejectEverything = new BookingRule() {
            @Override
            public boolean isAllowed(Member member, FitnessClass fitnessClass,
                                     List<Booking> classBookings, LocalDateTime now) {
                return false;
            }

            @Override
            public String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now) {
                return "test rule.";
            }
        };
        List<BookingRule> rules = new ArrayList<>();
        rules.add(rejectEverything);
        BookingService strictService = new BookingService(memberRepository, classRepository, bookingRepository, rules);

        assertNull(strictService.bookClass("M-001", "C-001"));
    }

    // Strategy, each rule can also be tested alone, without BookingService
    @Test
    void capacityRuleAloneCountsOnlyConfirmedBookings() {
        FitnessClass fitnessClass = classRepository.findById("C-001").get();
        Member member = memberRepository.findById("M-005").get();
        Booking confirmed = new Booking("B-0001", "M-001", "C-001", LocalDateTime.now(), Booking.CONFIRMED);
        Booking cancelled = new Booking("B-0002", "M-002", "C-001", LocalDateTime.now(), Booking.CANCELLED);
        List<Booking> bookings = new ArrayList<>();
        bookings.add(confirmed);
        bookings.add(cancelled);

        // 1 confirmed booking and 2 spots, so there is room
        assertTrue(new CapacityRule().isAllowed(member, fitnessClass, bookings, LocalDateTime.now()));

        bookings.add(new Booking("B-0003", "M-003", "C-001", LocalDateTime.now(), Booking.CONFIRMED));
        assertFalse(new CapacityRule().isAllowed(member, fitnessClass, bookings, LocalDateTime.now()));
    }

    // F4 and BR-4, cancelling a booking frees the spot
    @Test
    void cancellingABookingFreesTheSpot() {
        Booking booking = bookingService.bookClass("M-001", "C-001");
        assertEquals(1, bookingService.getRemainingSpots(classRepository.findById("C-001").get()));

        assertTrue(bookingService.cancelBooking("M-001", booking.getBookingId()));

        assertEquals(Booking.CANCELLED, bookingRepository.findById(booking.getBookingId()).get().getStatus());
        assertEquals(2, bookingService.getRemainingSpots(classRepository.findById("C-001").get()));
    }

    // BR-4, the freed spot can be booked by another member, and the first member can book again
    @Test
    void aCancelledSpotCanBeBookedAgain() {
        Booking first = bookingService.bookClass("M-001", "C-001");
        bookingService.bookClass("M-002", "C-001");
        bookingService.cancelBooking("M-001", first.getBookingId());

        assertNotNull(bookingService.bookClass("M-005", "C-001"));
        assertNull(bookingService.bookClass("M-001", "C-001")); // full again
    }

    // BR-4, only the owner can cancel a booking, and a booking cannot be cancelled twice
    @Test
    void memberCannotCancelSomeoneElsesBookingOrCancelTwice() {
        Booking booking = bookingService.bookClass("M-001", "C-001");

        assertFalse(bookingService.cancelBooking("M-002", booking.getBookingId()));
        assertTrue(bookingService.cancelBooking("M-001", booking.getBookingId()));
        assertFalse(bookingService.cancelBooking("M-001", booking.getBookingId()));
    }

    // BR-4, a booking cannot be cancelled after the class started
    @Test
    void cannotCancelABookingAfterTheClassStarted() {
        classRepository.save(new FitnessClass("C-002", "Old class", "Priya",
                LocalDateTime.now().minusHours(1), 10, FitnessClass.SCHEDULED));
        bookingRepository.save(new Booking("B-0001", "M-001", "C-002", LocalDateTime.now().minusDays(1), Booking.CONFIRMED));

        assertFalse(bookingService.cancelBooking("M-001", "B-0001"));
        assertEquals(Booking.CONFIRMED, bookingRepository.findById("B-0001").get().getStatus());
    }

    // Observer and BR-5, cancelling a class changes its confirmed bookings
    // a booking that the member already cancelled keeps the status CANCELLED
    @Test
    void cancellingAClassMarksItsConfirmedBookings() {
        Booking confirmed = bookingService.bookClass("M-001", "C-001");
        Booking memberCancelled = bookingService.bookClass("M-002", "C-001");
        bookingService.cancelBooking("M-002", memberCancelled.getBookingId());

        classService.cancelClass("C-001");

        assertEquals(Booking.CLASS_CANCELLED, bookingRepository.findById(confirmed.getBookingId()).get().getStatus());
        assertEquals(Booking.CANCELLED, bookingRepository.findById(memberCancelled.getBookingId()).get().getStatus());
    }

    // F6, the upcoming list shows confirmed bookings only, the history shows every booking
    @Test
    void upcomingBookingsLeaveOutCancelledOnesButHistoryKeepsThem() {
        Booking booking = bookingService.bookClass("M-001", "C-001");
        assertEquals(1, bookingService.getUpcomingBookings("M-001").size());

        bookingService.cancelBooking("M-001", booking.getBookingId());

        assertEquals(0, bookingService.getUpcomingBookings("M-001").size());
        assertEquals(1, bookingService.getBookingHistory("M-001").size());
    }

    // F6, the roster lists only the members with a confirmed booking
    @Test
    void rosterListsOnlyConfirmedMembers() {
        bookingService.bookClass("M-001", "C-001");
        Booking second = bookingService.bookClass("M-002", "C-001");
        bookingService.cancelBooking("M-002", second.getBookingId());

        List<Member> roster = bookingService.getRoster("C-001");

        assertEquals(1, roster.size());
        assertEquals("Maya", roster.get(0).getName());
    }

    // each new booking gets a different id
    @Test
    void bookingIdsAreDifferent() {
        Booking first = bookingService.bookClass("M-001", "C-001");
        Booking second = bookingService.bookClass("M-002", "C-001");

        assertEquals("B-0001", first.getBookingId());
        assertEquals("B-0002", second.getBookingId());
    }
}
