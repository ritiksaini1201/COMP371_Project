package comp371.gym.service;

import comp371.gym.domain.FitnessClass;
import comp371.gym.repository.FitnessClassRepository;
import comp371.gym.repository.memory.InMemoryFitnessClassRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// tests for F2 Browse and search classes and F5 Manage fitness classes
// they also test the subject side of the Observer pattern
class ClassServiceTest {

    private FitnessClassRepository classRepository;
    private ClassService service;
    private LocalDateTime tomorrow;

    @BeforeEach
    void setUp() {
        classRepository = new InMemoryFitnessClassRepository();
        service = new ClassService(classRepository);
        // the dates are relative to today, so the tests pass on any day
        tomorrow = LocalDateTime.now().plusDays(1);
    }

    // FR-6, a created class is saved as SCHEDULED
    @Test
    void createClassSavesAScheduledClass() {
        FitnessClass created = service.createClass("Yoga", "Priya", tomorrow, 20);

        assertNotNull(created);
        assertEquals("C-001", created.getClassId());
        assertEquals(FitnessClass.SCHEDULED, created.getStatus());
        assertTrue(classRepository.findById("C-001").isPresent());
    }

    // FR-6, rejection cases, the start must be in the future and the capacity at least 1
    @Test
    void createClassRejectsBadDetails() {
        assertNull(service.createClass("Yoga", "Priya", LocalDateTime.now().minusHours(1), 20));
        assertNull(service.createClass("Yoga", "Priya", tomorrow, 0));
        assertNull(service.createClass("", "Priya", tomorrow, 20));

        assertEquals(0, classRepository.findAll().size());
    }

    // FR-6, an update changes the stored class
    @Test
    void updateClassChangesTheDetails() {
        service.createClass("Yoga", "Priya", tomorrow, 20);

        assertTrue(service.updateClass("C-001", "Hot Yoga", "Priya", tomorrow.plusHours(2), 15));
        assertEquals("Hot Yoga", classRepository.findById("C-001").get().getName());
        assertEquals(15, classRepository.findById("C-001").get().getCapacity());
    }

    // BR-5, a cancelled class cannot be changed or cancelled again
    @Test
    void aCancelledClassCannotBeUpdatedOrCancelledAgain() {
        service.createClass("Yoga", "Priya", tomorrow, 20);

        assertTrue(service.cancelClass("C-001"));
        assertEquals(FitnessClass.CANCELLED, classRepository.findById("C-001").get().getStatus());
        assertFalse(service.cancelClass("C-001"));
        assertFalse(service.updateClass("C-001", "Other", "Priya", tomorrow, 20));
    }

    // Observer, every listener is told when a class is cancelled
    // the test listener only writes the class id into a list
    @Test
    void cancelClassTellsEveryListener() {
        List<String> told = new ArrayList<>();
        service.addCancelListener(fitnessClass -> told.add(fitnessClass.getClassId()));
        service.addCancelListener(fitnessClass -> told.add(fitnessClass.getClassId() + " again"));
        service.createClass("Yoga", "Priya", tomorrow, 20);

        service.cancelClass("C-001");

        assertEquals(2, told.size());
        assertEquals("C-001", told.get(0));
    }

    // Observer, nobody is told when the cancel did not happen
    @Test
    void listenersAreNotToldWhenTheCancelFails() {
        List<String> told = new ArrayList<>();
        service.addCancelListener(fitnessClass -> told.add(fitnessClass.getClassId()));

        assertFalse(service.cancelClass("C-099"));

        assertEquals(0, told.size());
    }

    // FR-3, the upcoming list is sorted by start time and leaves out classes that already started
    @Test
    void upcomingListIsSortedAndLeavesOutClassesThatStarted() {
        classRepository.save(new FitnessClass("C-001", "Late", "A", tomorrow.plusHours(5), 10, FitnessClass.SCHEDULED));
        classRepository.save(new FitnessClass("C-002", "Early", "B", tomorrow, 10, FitnessClass.SCHEDULED));
        classRepository.save(new FitnessClass("C-003", "Old", "C", LocalDateTime.now().minusDays(1), 10, FitnessClass.SCHEDULED));

        List<FitnessClass> upcoming = service.listUpcomingClasses();

        assertEquals(2, upcoming.size());
        assertEquals("Early", upcoming.get(0).getName());
        assertEquals("Late", upcoming.get(1).getName());
    }

    // FR-3, the search matches the class name or the instructor name and ignores upper and lower case
    @Test
    void searchMatchesNameOrInstructorIgnoringCase() {
        classRepository.save(new FitnessClass("C-001", "Morning Yoga", "Priya Sharma", tomorrow, 10, FitnessClass.SCHEDULED));
        classRepository.save(new FitnessClass("C-002", "Spin", "Marcus Brown", tomorrow, 10, FitnessClass.SCHEDULED));

        assertEquals(1, service.searchUpcomingClasses("YOGA").size());
        assertEquals(1, service.searchUpcomingClasses("marcus").size());
        assertEquals(0, service.searchUpcomingClasses("boxing").size());
    }

    // FR-8, an instructor sees only the classes with their name
    @Test
    void instructorSeesOnlyTheirOwnClasses() {
        classRepository.save(new FitnessClass("C-001", "Yoga", "Priya Sharma", tomorrow, 10, FitnessClass.SCHEDULED));
        classRepository.save(new FitnessClass("C-002", "Spin", "Marcus Brown", tomorrow, 10, FitnessClass.SCHEDULED));

        assertEquals(1, service.listClassesForInstructor("priya sharma").size());
        assertEquals("C-001", service.listClassesForInstructor("Priya Sharma").get(0).getClassId());
    }
}
