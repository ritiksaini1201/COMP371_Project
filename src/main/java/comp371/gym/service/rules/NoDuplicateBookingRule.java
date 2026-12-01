package comp371.gym.service.rules;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;

import java.time.LocalDateTime;
import java.util.List;

// BR-2, a member cannot have two confirmed bookings for the same class
// a cancelled booking does not count, so a member can book the class again after cancelling
public class NoDuplicateBookingRule implements BookingRule {

    @Override
    public boolean isAllowed(Member member, FitnessClass fitnessClass,
                             List<Booking> classBookings, LocalDateTime now) {
        for (Booking booking : classBookings) {
            if (booking.getMemberId().equals(member.getMemberId()) && booking.isConfirmed()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now) {
        return "this member already has a booking for this class.";
    }
}
