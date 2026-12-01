package comp371.gym.service.rules;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;

import java.time.LocalDateTime;
import java.util.List;

// Strategy pattern, this is the strategy interface
// BookingService holds a list of BookingRule objects and checks them one by one
// so a new rule can be added without changing BookingService
public interface BookingRule {

    // true when this rule allows the booking
    // classBookings is every booking of this class, including the cancelled ones
    // now is passed in so the tests do not depend on the real clock
    boolean isAllowed(Member member, FitnessClass fitnessClass,
                      List<Booking> classBookings, LocalDateTime now);

    // the reason shown to the member, it is only used when isAllowed returned false
    String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now);
}
