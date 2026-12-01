package comp371.gym.service.rules;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;

import java.time.LocalDateTime;
import java.util.List;

// BR-3 (second part), the class must still have a free spot
// only confirmed bookings use a spot, so a cancelled booking frees its spot (BR-4)
public class CapacityRule implements BookingRule {

    @Override
    public boolean isAllowed(Member member, FitnessClass fitnessClass,
                             List<Booking> classBookings, LocalDateTime now) {
        int confirmed = 0;
        for (Booking booking : classBookings) {
            if (booking.isConfirmed()) {
                confirmed++;
            }
        }
        return confirmed < fitnessClass.getCapacity();
    }

    @Override
    public String getMessage(Member member, FitnessClass fitnessClass, LocalDateTime now) {
        return "the class is full (" + fitnessClass.getCapacity() + " spots).";
    }
}
