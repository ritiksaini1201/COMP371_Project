package comp371.gym.service;

import comp371.gym.domain.FitnessClass;
import comp371.gym.repository.FitnessClassRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// F2 Browse and search classes and F5 Manage fitness classes
//
// this class is also the subject in the Observer pattern
// and tells every one of them when a class is cancelled
public class ClassService {

    private final FitnessClassRepository classRepository;
    private final List<ClassCancelListener> listeners = new ArrayList<>();

    public ClassService(FitnessClassRepository classRepository) {
        this.classRepository = classRepository;
    }

    // Main calls this once for each listener, for example BookingService
    public void addCancelListener(ClassCancelListener listener) {
        listeners.add(listener);
    }

    // FR-6, returns the new class, or null when the details were not valid
    public FitnessClass createClass(String name, String instructorName, LocalDateTime startTime, int capacity) {
        if (!detailsAreValid(name, instructorName, startTime, capacity)) {
            return null;
        }
        // nothing is ever deleted, so the number of classes plus one is always a new number
        String classId = String.format("C-%03d", classRepository.findAll().size() + 1);
        FitnessClass fitnessClass = new FitnessClass(classId, name, instructorName,
                startTime, capacity, FitnessClass.SCHEDULED);
        classRepository.save(fitnessClass);
        System.out.println("Created " + name + " as " + classId + ".");
        return fitnessClass;
    }

    // FR-6
    public boolean updateClass(String classId, String name, String instructorName,
                               LocalDateTime startTime, int capacity) {
        Optional<FitnessClass> found = classRepository.findById(classId);
        if (found.isEmpty()) {
            System.out.println("No class found with id " + classId + ".");
            return false;
        }
        if (!detailsAreValid(name, instructorName, startTime, capacity)) {
            return false;
        }
        FitnessClass fitnessClass = found.get();
        if (!fitnessClass.updateDetails(name, instructorName, startTime, capacity)) {
            System.out.println("A cancelled class cannot be changed.");
            return false;
        }
        classRepository.save(fitnessClass);
        System.out.println("Updated " + classId + ".");
        return true;
    }

    // FR-7 and BR-5
    public boolean cancelClass(String classId) {
        Optional<FitnessClass> found = classRepository.findById(classId);
        if (found.isEmpty()) {
            System.out.println("No class found with id " + classId + ".");
            return false;
        }
        FitnessClass fitnessClass = found.get();
        if (!fitnessClass.cancel()) {
            System.out.println("This class is already cancelled.");
            return false;
        }
        classRepository.save(fitnessClass);
        // the listeners are told after the class is saved, so they see the cancelled status
        for (ClassCancelListener listener : listeners) {
            listener.onClassCancelled(fitnessClass);
        }
        System.out.println("Cancelled " + fitnessClass.getName() + " (" + classId + ").");
        return true;
    }

    // FR-3, the classes that have not started yet, sorted by start time
    // cancelled classes are included so members can see that the class is cancelled
    public List<FitnessClass> listUpcomingClasses() {
        LocalDateTime now = LocalDateTime.now();
        List<FitnessClass> upcoming = new ArrayList<>();
        for (FitnessClass fitnessClass : classRepository.findAll()) {
            if (!fitnessClass.hasStarted(now)) {
                upcoming.add(fitnessClass);
            }
        }
        upcoming.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        return upcoming;
    }

    // FR-3, matches the class name or the instructor name, upper and lower case do not matter
    public List<FitnessClass> searchUpcomingClasses(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        List<FitnessClass> matches = new ArrayList<>();
        for (FitnessClass fitnessClass : listUpcomingClasses()) {
            if (fitnessClass.getName().toLowerCase().contains(lowerKeyword)
                    || fitnessClass.getInstructorName().toLowerCase().contains(lowerKeyword)) {
                matches.add(fitnessClass);
            }
        }
        return matches;
    }

    // FR-8, the classes that one instructor teaches
    public List<FitnessClass> listClassesForInstructor(String instructorName) {
        List<FitnessClass> result = new ArrayList<>();
        for (FitnessClass fitnessClass : classRepository.findAll()) {
            if (fitnessClass.getInstructorName().equalsIgnoreCase(instructorName)) {
                result.add(fitnessClass);
            }
        }
        return result;
    }

    public List<FitnessClass> listAllClasses() {
        return classRepository.findAll();
    }

    public Optional<FitnessClass> findClass(String classId) {
        return classRepository.findById(classId);
    }

    // prints the reason and returns false when something is wrong
    private boolean detailsAreValid(String name, String instructorName, LocalDateTime startTime, int capacity) {
        if (name.isBlank() || instructorName.isBlank()) {
            System.out.println("Rejected: the class name and the instructor are required.");
            return false;
        }
        if (capacity < 1) {
            System.out.println("Rejected: the capacity must be at least 1.");
            return false;
        }
        if (!startTime.isAfter(LocalDateTime.now())) {
            System.out.println("Rejected: the start time must be in the future.");
            return false;
        }
        return true;
    }
}
