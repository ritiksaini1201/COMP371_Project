package comp371.gym.service.rules;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;

import java.time.LocalDateTime;
import java.util.List;

// BR-3 (first part), the class must not be cancelled and must not have started yet
public class ClassOpenRule implements BookingRule {

    @Override
    public boolean isAllowed(Member member, FitnessClass fitnessClass,
                             List<Booking> classBookings, LocalDateTime now) {
        return !fitnessClass.isCancelled() && !fitnessClass.hasStarted(now);
    }

    @Override
    public String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now) {
        if (fitnessClass.isCancelled()) {
            return "this class has been cancelled.";
        }
        return "this class has already started.";
    }
}
