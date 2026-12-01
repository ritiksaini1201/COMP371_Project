package comp371.gym;

import comp371.gym.repository.BookingRepository;
import comp371.gym.repository.FitnessClassRepository;
import comp371.gym.repository.MemberRepository;
import comp371.gym.repository.memory.InMemoryBookingRepository;
import comp371.gym.repository.memory.InMemoryFitnessClassRepository;
import comp371.gym.repository.memory.InMemoryMemberRepository;
import comp371.gym.repository.mongo.MongoBookingRepository;
import comp371.gym.repository.mongo.MongoConnection;
import comp371.gym.repository.mongo.MongoFitnessClassRepository;
import comp371.gym.repository.mongo.MongoMemberRepository;
import comp371.gym.service.BookingService;
import comp371.gym.service.ClassService;
import comp371.gym.service.MemberService;
import comp371.gym.service.rules.BookingRule;
import comp371.gym.service.rules.CapacityRule;
import comp371.gym.service.rules.ClassOpenRule;
import comp371.gym.service.rules.NoDuplicateBookingRule;
import comp371.gym.service.rules.ValidMembershipRule;
import comp371.gym.ui.ConsoleMenu;

import java.util.ArrayList;
import java.util.List;

// Main is the only class that creates the objects and connects them
// no other class decides which repository or which rules are used
//
// by default the data is stored in MongoDB
//   --memory   keeps the data in lists instead, nothing is saved when the program ends
//   --reset    deletes the stored data and loads the sample data again, MongoDB only
public class Main {

    public static void main(String[] args) {
        boolean useMemory = hasFlag(args, "--memory");
        boolean reset = hasFlag(args, "--reset");

        MemberRepository memberRepository;
        FitnessClassRepository classRepository;
        BookingRepository bookingRepository;
        MongoConnection connection = null;

        // Repository pattern, this is the only place that chooses the storage
        if (useMemory) {
            System.out.println("Using in-memory storage. The data is lost when the program ends.");
            memberRepository = new InMemoryMemberRepository();
            classRepository = new InMemoryFitnessClassRepository();
            bookingRepository = new InMemoryBookingRepository();
        } else {
            connection = MongoConnection.fromEnvironment();
            if (connection == null) {
                System.out.println("The MONGODB_URI environment variable is not set.");
                System.out.println("Set it to your MongoDB connection string, or run with --memory to try the program without a database.");
                return;
            }
            if (reset) {
                connection.dropDatabase();
                System.out.println("Stored data deleted. Fresh sample data will be loaded.");
            }
            System.out.println("Using MongoDB.");
            memberRepository = new MongoMemberRepository(connection.getDatabase());
            classRepository = new MongoFitnessClassRepository(connection.getDatabase());
            bookingRepository = new MongoBookingRepository(connection.getDatabase());
        }

        SampleData.loadIfEmpty(memberRepository, classRepository);

        // Strategy pattern, these are the booking rules and the order in which they are checked
        List<BookingRule> rules = new ArrayList<>();
        rules.add(new ValidMembershipRule());
        rules.add(new ClassOpenRule());
        rules.add(new NoDuplicateBookingRule());
        rules.add(new CapacityRule());

        MemberService memberService = new MemberService(memberRepository);
        ClassService classService = new ClassService(classRepository);
        BookingService bookingService = new BookingService(memberRepository, classRepository, bookingRepository, rules);

        // Observer pattern, BookingService wants to know when a class is cancelled
        classService.addCancelListener(bookingService);

        new ConsoleMenu(memberService, classService, bookingService).run();

        if (connection != null) {
            connection.close();
        }
    }

    // true when the flag was typed after the program name
    private static boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (arg.equals(flag)) {
                return true;
            }
        }
        return false;
    }
}
