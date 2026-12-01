package comp371.gym.domain;

import java.time.LocalDateTime;

// one booking of one member in one class
// it keeps the member id and the class id, not a copy of the Member or the FitnessClass
// this way a change to the member or the class is never out of date inside the booking
//
// a booking is never deleted, only its status changes, so the history is kept
// CONFIRMED          the booking holds a spot in the class
// CANCELLED          the member cancelled the booking
// CLASS_CANCELLED    the gym cancelled the whole class
public class Booking {

    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";
    public static final String CLASS_CANCELLED = "CLASS_CANCELLED";

    private final String bookingId;     // for example B-0001
    private final String memberId;
    private final String classId;
    private final LocalDateTime bookedAt;
    private String status;

    public Booking(String bookingId, String memberId, String classId, LocalDateTime bookedAt, String status) {
        this.bookingId = bookingId;
        this.memberId = memberId;
        this.classId = classId;
        this.bookedAt = bookedAt;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public String getMemberId() { return memberId; }
    public String getClassId() { return classId; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public String getStatus() { return status; }

    public boolean isConfirmed() {
        return CONFIRMED.equals(status);
    }

    // BR-4, the member cancels the booking
    // returns false and changes nothing when the booking is not CONFIRMED
    public boolean cancel() {
        if (!isConfirmed()) {
            return false;
        }
        status = CANCELLED;
        return true;
    }

    // BR-5, staff cancel the whole class
    // only a CONFIRMED booking changes, so a booking that the member already cancelled keeps its status
    public boolean cancelBecauseClassCancelled() {
        if (!isConfirmed()) {
            return false;
        }
        status = CLASS_CANCELLED;
        return true;
    }

    @Override
    public String toString() {
        return "Booking{" + bookingId + ", member " + memberId + ", class " + classId
                + ", booked " + bookedAt + ", " + status + "}";
    }
}
