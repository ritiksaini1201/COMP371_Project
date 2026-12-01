package comp371.gym;

import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;
import comp371.gym.repository.FitnessClassRepository;
import comp371.gym.repository.MemberRepository;

import java.time.LocalDate;
import java.time.LocalTime;

// adds a few members and classes the first time the program runs on an empty database
// so there is something to book during the demonstration
// it does nothing when members already exist, so the saved data is never overwritten
//
// the class dates are based on today, so they are always in the future
// the members cover each business rule that the demonstration has to show
//   M-001 and M-002 are active
//   M-003 is suspended, which shows BR-1
//   M-004 is expired, which also shows BR-1
// class C-002 has only 2 spots, so a full class is easy to show (BR-3)
public class SampleData {

    public static void loadIfEmpty(MemberRepository members, FitnessClassRepository classes) {
        if (!members.findAll().isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();

        members.save(new Member("M-001", "Maya Singh", "maya.singh@student.ufv.ca",
                Member.ACTIVE, today.plusMonths(4)));
        members.save(new Member("M-002", "Sam Patel", "sam.patel@student.ufv.ca",
                Member.ACTIVE, today.plusMonths(4)));
        members.save(new Member("M-003", "Alex Chen", "alex.chen@student.ufv.ca",
                Member.SUSPENDED, today.plusMonths(2)));
        members.save(new Member("M-004", "Jordan Lee", "jordan.lee@student.ufv.ca",
                Member.ACTIVE, today.minusDays(5)));

        classes.save(new FitnessClass("C-001", "Morning Yoga", "Priya Sharma",
                today.plusDays(1).atTime(LocalTime.of(7, 30)), FitnessClass.DEFAULT_CAPACITY, FitnessClass.SCHEDULED));
        classes.save(new FitnessClass("C-002", "Spin", "Marcus Brown",
                today.plusDays(1).atTime(LocalTime.of(17, 0)), 2, FitnessClass.SCHEDULED));
        classes.save(new FitnessClass("C-003", "Strength Training", "Marcus Brown",
                today.plusDays(2).atTime(LocalTime.of(12, 0)), FitnessClass.DEFAULT_CAPACITY, FitnessClass.SCHEDULED));
        classes.save(new FitnessClass("C-004", "Evening Yoga", "Priya Sharma",
                today.plusDays(3).atTime(LocalTime.of(18, 0)), FitnessClass.DEFAULT_CAPACITY, FitnessClass.SCHEDULED));
    }
}
