package comp371.gym.ui;

import comp371.gym.domain.Booking;
import comp371.gym.domain.FitnessClass;
import comp371.gym.domain.Member;
import comp371.gym.service.BookingService;
import comp371.gym.service.ClassService;
import comp371.gym.service.MemberService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

// the console menus for the three kinds of users
// this class only reads input and prints output
// every decision is made in the services, so the rules are the same no matter who calls them
public class ConsoleMenu {

    private final MemberService memberService;
    private final ClassService classService;
    private final BookingService bookingService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(MemberService memberService, ClassService classService, BookingService bookingService) {
        this.memberService = memberService;
        this.classService = classService;
        this.bookingService = bookingService;
    }

    // the first menu, it runs until the user chooses 0
    public void run() {
        System.out.println("=== Campus Recreation: Gym Membership and Class Booking ===");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("Who is using the system?");
            System.out.println("1. Gym member");
            System.out.println("2. Gym staff");
            System.out.println("3. Fitness instructor");
            System.out.println("0. Exit");
            String choice = readText("Choose: ");
            if (choice.equals("1")) {
                memberMenu();
            } else if (choice.equals("2")) {
                staffMenu();
            } else if (choice.equals("3")) {
                instructorMenu();
            } else if (choice.equals("0")) {
                running = false;
            } else {
                System.out.println("Please choose 0 to 3.");
            }
        }
        System.out.println("Goodbye.");
    }

    // member menu, F2 F3 F4 and F6
    private void memberMenu() {
        String memberId = readId("Enter your member id (for example M-001): ");
        Optional<Member> member = memberService.findMember(memberId);
        if (member.isEmpty()) {
            System.out.println("No member found with id " + memberId + ".");
            return;
        }
        System.out.println("Welcome, " + member.get().getName() + ". Membership: " + member.get().getStatus()
                + ", expires " + member.get().getExpiryDate() + ".");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("1. Browse upcoming classes");
            System.out.println("2. Search classes by name or instructor");
            System.out.println("3. Book a class");
            System.out.println("4. Cancel a booking");
            System.out.println("5. My upcoming bookings");
            System.out.println("6. My booking history");
            System.out.println("0. Back");
            String choice = readText("Choose: ");
            if (choice.equals("1")) {
                printClasses(classService.listUpcomingClasses());
            } else if (choice.equals("2")) {
                printClasses(classService.searchUpcomingClasses(readText("Keyword: ")));
            } else if (choice.equals("3")) {
                bookingService.bookClass(memberId, readId("Class id (for example C-001): "));
            } else if (choice.equals("4")) {
                bookingService.cancelBooking(memberId, readId("Booking id (for example B-0001): "));
            } else if (choice.equals("5")) {
                printBookings(bookingService.getUpcomingBookings(memberId));
            } else if (choice.equals("6")) {
                printBookings(bookingService.getBookingHistory(memberId));
            } else if (choice.equals("0")) {
                back = true;
            } else {
                System.out.println("Please choose 0 to 6.");
            }
        }
    }

    // staff menu, F1 F5 and the roster part of F6
    private void staffMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("1. Register a member");
            System.out.println("2. Suspend a membership");
            System.out.println("3. Activate a membership");
            System.out.println("4. Renew a membership");
            System.out.println("5. Update member contact details");
            System.out.println("6. List members");
            System.out.println("7. Create a class");
            System.out.println("8. Update a class");
            System.out.println("9. Cancel a class");
            System.out.println("10. List all classes");
            System.out.println("11. View a class roster");
            System.out.println("0. Back");
            String choice = readText("Choose: ");
            if (choice.equals("1")) {
                String name = readText("Name: ");
                String email = readText("Email: ");
                LocalDate expiry = readDate("Membership expiry date (yyyy-mm-dd): ");
                if (expiry != null) {
                    memberService.registerMember(name, email, expiry);
                }
            } else if (choice.equals("2")) {
                memberService.suspend(readId("Member id: "));
            } else if (choice.equals("3")) {
                memberService.activate(readId("Member id: "));
            } else if (choice.equals("4")) {
                String memberId = readId("Member id: ");
                LocalDate expiry = readDate("New expiry date (yyyy-mm-dd): ");
                if (expiry != null) {
                    memberService.renew(memberId, expiry);
                }
            } else if (choice.equals("5")) {
                String memberId = readId("Member id: ");
                memberService.updateContact(memberId, readText("New name: "), readText("New email: "));
            } else if (choice.equals("6")) {
                printMembers(memberService.listMembers());
            } else if (choice.equals("7")) {
                createClass();
            } else if (choice.equals("8")) {
                updateClass();
            } else if (choice.equals("9")) {
                classService.cancelClass(readId("Class id: "));
            } else if (choice.equals("10")) {
                printClasses(classService.listAllClasses());
            } else if (choice.equals("11")) {
                printRoster(readId("Class id: "));
            } else if (choice.equals("0")) {
                back = true;
            } else {
                System.out.println("Please choose 0 to 11.");
            }
        }
    }

    private void createClass() {
        String name = readText("Class name: ");
        String instructor = readText("Instructor: ");
        LocalDateTime start = readDateTime("Start (yyyy-mm-dd hh:mm): ");
        String capacityText = readText("Capacity (press Enter for " + FitnessClass.DEFAULT_CAPACITY + "): ");
        if (start == null) {
            return;
        }
        int capacity = FitnessClass.DEFAULT_CAPACITY;
        if (!capacityText.isEmpty()) {
            try {
                capacity = Integer.parseInt(capacityText);
            } catch (NumberFormatException e) {
                System.out.println("The capacity must be a whole number. Nothing was created.");
                return;
            }
        }
        classService.createClass(name, instructor, start, capacity);
    }

    // an empty answer keeps the current value of that field
    private void updateClass() {
        String classId = readId("Class id: ");
        Optional<FitnessClass> found = classService.findClass(classId);
        if (found.isEmpty()) {
            System.out.println("No class found with id " + classId + ".");
            return;
        }
        FitnessClass current = found.get();
        System.out.println("Press Enter to keep the current value.");
        String name = readText("Class name [" + current.getName() + "]: ");
        String instructor = readText("Instructor [" + current.getInstructorName() + "]: ");
        String start = readText("Start [" + formatTime(current.getStartTime()) + "] (yyyy-mm-dd hh:mm): ");
        String capacity = readText("Capacity [" + current.getCapacity() + "]: ");
        try {
            classService.updateClass(classId,
                    name.isEmpty() ? current.getName() : name,
                    instructor.isEmpty() ? current.getInstructorName() : instructor,
                    start.isEmpty() ? current.getStartTime() : LocalDateTime.parse(start.replace(' ', 'T')),
                    capacity.isEmpty() ? current.getCapacity() : Integer.parseInt(capacity));
        } catch (RuntimeException e) {
            System.out.println("That date or number was not in the right format. Nothing was changed.");
        }
    }

    // instructor menu, the roster part of F6
    // an instructor can only open the roster of a class that has their name
    private void instructorMenu() {
        String instructorName = readText("Enter your name as it appears on the schedule: ");
        List<FitnessClass> classes = classService.listClassesForInstructor(instructorName);
        if (classes.isEmpty()) {
            System.out.println("No classes are assigned to " + instructorName + ".");
            return;
        }
        printClasses(classes);
        String classId = readId("Enter a class id to see its roster, or press Enter to go back: ");
        if (classId.isEmpty()) {
            return;
        }
        for (FitnessClass fitnessClass : classes) {
            if (fitnessClass.getClassId().equals(classId)) {
                printRoster(classId);
                return;
            }
        }
        System.out.println("That class is not assigned to you.");
    }

    // printing

    private void printClasses(List<FitnessClass> classes) {
        if (classes.isEmpty()) {
            System.out.println("No classes found.");
            return;
        }
        System.out.printf("%-6s %-18s %-16s %-17s %-10s %s%n", "Id", "Class", "Instructor", "Start", "Status", "Spots left");
        for (FitnessClass c : classes) {
            String spots = c.isCancelled() ? "-" : bookingService.getRemainingSpots(c) + " of " + c.getCapacity();
            System.out.printf("%-6s %-18s %-16s %-17s %-10s %s%n", c.getClassId(), c.getName(),
                    c.getInstructorName(), formatTime(c.getStartTime()), c.getStatus(), spots);
        }
    }

    private void printBookings(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        System.out.printf("%-8s %-18s %-17s %s%n", "Booking", "Class", "Start", "Status");
        for (Booking b : bookings) {
            Optional<FitnessClass> c = classService.findClass(b.getClassId());
            String className = c.isPresent() ? c.get().getName() : b.getClassId();
            String start = c.isPresent() ? formatTime(c.get().getStartTime()) : "";
            System.out.printf("%-8s %-18s %-17s %s%n", b.getBookingId(), className, start, b.getStatus());
        }
    }

    private void printMembers(List<Member> members) {
        if (members.isEmpty()) {
            System.out.println("No members yet.");
            return;
        }
        System.out.printf("%-6s %-20s %-28s %-10s %s%n", "Id", "Name", "Email", "Status", "Expires");
        for (Member m : members) {
            System.out.printf("%-6s %-20s %-28s %-10s %s%n", m.getMemberId(), m.getName(),
                    m.getEmail(), m.getStatus(), m.getExpiryDate());
        }
    }

    private void printRoster(String classId) {
        Optional<FitnessClass> fitnessClass = classService.findClass(classId);
        if (fitnessClass.isEmpty()) {
            System.out.println("No class found with id " + classId + ".");
            return;
        }
        List<Member> roster = bookingService.getRoster(classId);
        System.out.println("Roster for " + fitnessClass.get().getName() + " (" + roster.size()
                + " of " + fitnessClass.get().getCapacity() + " spots taken):");
        if (roster.isEmpty()) {
            System.out.println("  No one is booked yet.");
        }
        for (Member m : roster) {
            System.out.println("  " + m.getMemberId() + "  " + m.getName() + "  " + m.getEmail());
        }
    }

    // reading input

    private String readText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "0"; // the input ended, so act like the user chose Exit or Back
        }
        return scanner.nextLine().trim();
    }

    // ids are typed in upper case in the data, so M-001 and m-001 both work
    private String readId(String prompt) {
        return readText(prompt).toUpperCase();
    }

    // returns null and prints a message when the text is not a date
    private LocalDate readDate(String prompt) {
        try {
            return LocalDate.parse(readText(prompt));
        } catch (RuntimeException e) {
            System.out.println("That date was not in the format yyyy-mm-dd.");
            return null;
        }
    }

    // returns null and prints a message when the text is not a date and time
    private LocalDateTime readDateTime(String prompt) {
        try {
            return LocalDateTime.parse(readText(prompt).replace(' ', 'T'));
        } catch (RuntimeException e) {
            System.out.println("That date and time were not in the format yyyy-mm-dd hh:mm.");
            return null;
        }
    }

    private String formatTime(LocalDateTime time) {
        return time.toString().replace('T', ' ');
    }
}
