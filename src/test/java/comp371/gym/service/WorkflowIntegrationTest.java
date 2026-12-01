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
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// one test that uses the three services together, the way a real day at the gym goes
// it checks that the parts work together and not only alone
// staff register a member and create a class, the member books, staff cancel the class,
// and the member then sees the right status in the booking history
class WorkflowIntegrationTest {

    @Test
    void registerBookCancelClassAndCheckHistory() {
        // the same wiring as in Main
        MemberRepository memberRepository = new InMemoryMemberRepository();
        FitnessClassRepository classRepository = new InMemoryFitnessClassRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        List<BookingRule> rules = new ArrayList<>();
        rules.add(new ValidMembershipRule());
        rules.add(new ClassOpenRule());
        rules.add(new NoDuplicateBookingRule());
        rules.add(new CapacityRule());
        MemberService memberService = new MemberService(memberRepository);
        ClassService classService = new ClassService(classRepository);
        BookingService bookingService = new BookingService(memberRepository, classRepository, bookingRepository, rules);
        classService.addCancelListener(bookingService);

        // staff register a member and create a class
        Member member = memberService.registerMember("Maya Singh", "maya@ufv.ca", LocalDate.now().plusMonths(3));
        FitnessClass fitnessClass = classService.createClass("Yoga", "Priya", LocalDateTime.now().plusDays(2), 5);
        assertNotNull(member);
        assertNotNull(fitnessClass);

        // the member books, and the spot count goes down
        Booking booking = bookingService.bookClass(member.getMemberId(), fitnessClass.getClassId());
        assertNotNull(booking);
        assertEquals(4, bookingService.getRemainingSpots(fitnessClass));
        assertEquals(1, bookingService.getRoster(fitnessClass.getClassId()).size());

        // staff cancel the class, so the booking is cancelled by the Observer
        classService.cancelClass(fitnessClass.getClassId());
        assertEquals(Booking.CLASS_CANCELLED, bookingService.getBookingHistory(member.getMemberId()).get(0).getStatus());
        assertEquals(0, bookingService.getUpcomingBookings(member.getMemberId()).size());
        assertEquals(0, bookingService.getRoster(fitnessClass.getClassId()).size());

        // nobody can book the cancelled class any more
        assertNull(bookingService.bookClass(member.getMemberId(), fitnessClass.getClassId()));
    }
}
