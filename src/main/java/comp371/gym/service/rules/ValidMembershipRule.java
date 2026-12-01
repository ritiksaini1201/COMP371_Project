package comp371.gym.service.rules;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;

import java.time.LocalDateTime;
import java.util.List;

// BR-1, only a member with an ACTIVE membership that has not expired can book
// the message says if the membership is expired or suspended, so the member knows what to fix
public class ValidMembershipRule implements BookingRule {

    @Override
    public boolean isAllowed(Member member, FitnessClass fitnessClass,
                             List<Booking> classBookings, LocalDateTime now) {
        return member.hasValidMembership(now.toLocalDate());
    }

    @Override
    public String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now) {
        if (member.isExpired(now.toLocalDate())) {
            return "the membership expired on " + member.getExpiryDate() + ".";
        }
        return "the membership is suspended.";
    }
}
