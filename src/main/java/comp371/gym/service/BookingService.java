package comp371.gym.service;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;
import comp371.gym.repository.BookingRepository;
import comp371.gym.repository.FitnessClassRepository;
import comp371.gym.repository.MemberRepository;
import comp371.gym.service.rules.BookingRule;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// F3 Book a class, F4 Cancel a booking and F6 View bookings and rosters
//
// this class takes part in two patterns
// Strategy, the list of BookingRule objects decides if a booking is allowed
// Observer, it implements ClassCancelListener, so it cancels the bookings of a class that staff cancel
public class BookingService implements ClassCancelListener {

    private final MemberRepository memberRepository;
    private final FitnessClassRepository classRepository;
    private final BookingRepository bookingRepository;
    private final List<BookingRule> rules;

    public BookingService(MemberRepository memberRepository, FitnessClassRepository classRepository,
                          BookingRepository bookingRepository, List<BookingRule> rules) {
        this.memberRepository = memberRepository;
        this.classRepository = classRepository;
        this.bookingRepository = bookingRepository;
        this.rules = rules;
    }

    // FR-4, returns the new booking, or null when the booking was rejected
    public Booking bookClass(String memberId, String classId) {
        Optional<Member> member = memberRepository.findById(memberId);
        if (member.isEmpty()) {
            System.out.println("Booking rejected: no member found with id " + memberId + ".");
            return null;
        }
        Optional<FitnessClass> fitnessClass = classRepository.findById(classId);
        if (fitnessClass.isEmpty()) {
            System.out.println("Booking rejected: no class found with id " + classId + ".");
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        List<Booking> classBookings = bookingRepository.findByClass(classId);

        // the rules are checked in order and the first one that says no stops the booking
        for (BookingRule rule : rules) {
            if (!rule.isAllowed(member.get(), fitnessClass.get(), classBookings, now)) {
                System.out.println("Booking rejected: " + rule.getMessage(member.get(), fitnessClass.get(), now));
                return null;
            }
        }

        // bookings are never deleted, so the number of bookings plus one is always a new number
        String bookingId = String.format("B-%04d", bookingRepository.findAll().size() + 1);
        Booking booking = new Booking(bookingId, memberId, classId, now, Booking.CONFIRMED);
        bookingRepository.save(booking);
        System.out.println("Booking " + bookingId + " confirmed for " + fitnessClass.get().getName()
                + " on " + fitnessClass.get().getStartTime().toString().replace('T', ' ') + ".");
        return booking;
    }

    // FR-5 and BR-4, the member cancels their own booking and the spot is free again
    public boolean cancelBooking(String memberId, String bookingId) {
        Optional<Booking> found = bookingRepository.findById(bookingId);
        if (found.isEmpty() || !found.get().getMemberId().equals(memberId)) {
            System.out.println("Cancel rejected: no booking " + bookingId + " found for this member.");
            return false;
        }
        Booking booking = found.get();
        Optional<FitnessClass> fitnessClass = classRepository.findById(booking.getClassId());
        if (fitnessClass.isPresent() && fitnessClass.get().hasStarted(LocalDateTime.now())) {
            System.out.println("Cancel rejected: the class has already started.");
            return false;
        }
        if (!booking.cancel()) {
            System.out.println("Cancel rejected: only a confirmed booking can be cancelled. This one is "
                    + booking.getStatus() + ".");
            return false;
        }
        bookingRepository.save(booking);
        System.out.println("Booking " + bookingId + " cancelled. The spot is free for someone else.");
        return true;
    }

    // Observer method, ClassService calls this after staff cancel a class (BR-5)
    // every confirmed booking of that class becomes CLASS_CANCELLED
    // a booking that the member already cancelled is left as it is
    @Override
    public void onClassCancelled(FitnessClass cancelledClass) {
        for (Booking booking : bookingRepository.findByClass(cancelledClass.getClassId())) {
            if (booking.cancelBecauseClassCancelled()) {
                bookingRepository.save(booking);
            }
        }
    }

    // FR-8, confirmed bookings for classes that have not started yet
    public List<Booking> getUpcomingBookings(String memberId) {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> upcoming = new ArrayList<>();
        for (Booking booking : bookingRepository.findByMember(memberId)) {
            Optional<FitnessClass> fitnessClass = classRepository.findById(booking.getClassId());
            if (booking.isConfirmed() && fitnessClass.isPresent() && !fitnessClass.get().hasStarted(now)) {
                upcoming.add(booking);
            }
        }
        return upcoming;
    }

    // FR-8, every booking the member has made, including the cancelled ones
    public List<Booking> getBookingHistory(String memberId) {
        return bookingRepository.findByMember(memberId);
    }

    // FR-8, the members who have a confirmed booking for the class
    public List<Member> getRoster(String classId) {
        List<Member> roster = new ArrayList<>();
        for (Booking booking : bookingRepository.findByClass(classId)) {
            Optional<Member> member = memberRepository.findById(booking.getMemberId());
            if (booking.isConfirmed() && member.isPresent()) {
                roster.add(member.get());
            }
        }
        return roster;
    }

    // FR-3, the spots left are counted from the confirmed bookings and are never stored
    public int getRemainingSpots(FitnessClass fitnessClass) {
        int confirmed = 0;
        for (Booking booking : bookingRepository.findByClass(fitnessClass.getClassId())) {
            if (booking.isConfirmed()) {
                confirmed++;
            }
        }
        // staff can lower the capacity after people have booked, the existing bookings stay
        // so the number is never below 0 and nobody else can book until a spot is free
        int spotsLeft = fitnessClass.getCapacity() - confirmed;
        if (spotsLeft < 0) {
            return 0;
        }
        return spotsLeft;
    }
}
