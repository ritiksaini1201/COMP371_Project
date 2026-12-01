package comp371.gym.domain;

import java.time.LocalDateTime;

// one class on the schedule, for example Morning Yoga on a certain day at 7:30
// the instructor is stored as a name because instructors do not log in
// and have no other data in our scope
//
// the number of free spots is not stored here
// it is counted from the confirmed bookings, so it can never get out of step with them
public class FitnessClass {

    public static final String SCHEDULED = "SCHEDULED";
    public static final String CANCELLED = "CANCELLED";

    // the usual class size, staff can choose another size when they create a class
    public static final int DEFAULT_CAPACITY = 20;

    private final String classId;       // for example C-001
    private String name;
    private String instructorName;
    private LocalDateTime startTime;
    private int capacity;
    private String status;              // SCHEDULED or CANCELLED

    public FitnessClass(String classId, String name, String instructorName,
                        LocalDateTime startTime, int capacity, String status) {
        this.classId = classId;
        this.name = name;
        this.instructorName = instructorName;
        this.startTime = startTime;
        this.capacity = capacity;
        this.status = status;
    }

    public String getClassId() { return classId; }
    public String getName() { return name; }
    public String getInstructorName() { return instructorName; }
    public LocalDateTime getStartTime() { return startTime; }
    public int getCapacity() { return capacity; }
    public String getStatus() { return status; }

    public boolean isCancelled() {
        return CANCELLED.equals(status);
    }

    // the time is passed in so the tests do not depend on the real clock
    public boolean hasStarted(LocalDateTime now) {
        return now.isAfter(startTime);
    }

    // returns false when the class was already cancelled, so nothing changed
    public boolean cancel() {
        if (isCancelled()) {
            return false;
        }
        status = CANCELLED;
        return true;
    }

    // a cancelled class cannot be changed, so this returns false for it
    public boolean updateDetails(String newName, String newInstructorName,
                                 LocalDateTime newStartTime, int newCapacity) {
        if (isCancelled()) {
            return false;
        }
        this.name = newName;
        this.instructorName = newInstructorName;
        this.startTime = newStartTime;
        this.capacity = newCapacity;
        return true;
    }

    @Override
    public String toString() {
        return "FitnessClass{" + classId + ", " + name + ", " + instructorName + ", "
                + startTime + ", capacity " + capacity + ", " + status + "}";
    }
}
