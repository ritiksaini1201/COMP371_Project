# Gym Membership and Class Booking System

COMP 371 course project, Group 2 (Gurmannat Kaur and Ritik Saini), Fall 2026.

This is a console program for a campus recreation center. Staff register members and manage the class schedule. Members browse, book and cancel fitness classes. Instructors view the roster of their classes. Before a booking is confirmed, the program checks that the membership is active and not expired, that the member has not already booked the class, and that the class is open and has a free spot. The data is stored in MongoDB.

| Item | Detail |
|------|--------|
| Git repository | https://github.com/ritiksaini1201/COMP371_Project |
| Demonstration video | https://youtu.be/VTgYkwsjSk4 |

## Requirements

- JDK 21. Exact version used: Eclipse Adoptium (Temurin) JDK 21.0.12 (install folder `jdk-21.0.12.101-hotspot`). Check it with `java -version`.
- Maven 3.9 or later.
- A MongoDB Atlas cluster (recommended) or a local MongoDB server.

## Build and dependencies

Maven downloads the dependencies that are listed in `pom.xml`: the MongoDB Java driver 5.2.1, slf4j-nop 2.0.16 (it silences the driver log messages) and JUnit Jupiter 5.11.3 for the tests.

```
mvn compile
```

## MongoDB configuration

The connection string is read from the environment variable `MONGODB_URI`, so a password is never written in the code, in this file or in Git.

1. In Atlas, create a cluster and a database user, and add your IP address under Network Access.
2. Copy the connection string. It looks like `mongodb+srv://<username>:<password>@<cluster>/`.
3. Set the variable before you run the program.

Windows (PowerShell):
```
$env:MONGODB_URI = "mongodb+srv://<username>:<password>@<cluster>/"
```
macOS or Linux:
```
export MONGODB_URI="mongodb+srv://<username>:<password>@<cluster>/"
```
In Eclipse, open Run Configurations, choose the Main configuration, and add `MONGODB_URI` on the Environment tab.

The database name is `gym_booking`. Set `MONGODB_DATABASE` to use another name. The program creates three collections, `members`, `classes` and `bookings`. For a local server use `mongodb://localhost:27017` as the connection string.

## Run the application

```
mvn exec:java
```

When the program is started on an empty database it loads sample data (see below). The data is saved, so it is still there the next time the program starts. The sample classes are in the next 1 to 3 days, so they become past classes after a few days. To delete the stored data and load fresh sample data, run:

```
mvn exec:java -Dexec.args="--reset"
```

To try the program without a database (nothing is saved when it ends):

```
mvn exec:java -Dexec.args="--memory"
```

In the first menu, choose 1 for a gym member, 2 for gym staff or 3 for a fitness instructor.

## Sample data

| Member id | Name | Membership | What it shows |
|-----------|------|------------|---------------|
| M-001 | Maya Singh | Active | A normal booking |
| M-002 | Sam Patel | Active | A second booking, and the full class |
| M-003 | Alex Chen | Suspended | BR-1 refuses the booking |
| M-004 | Jordan Lee | Expired | BR-1 refuses the booking |

| Class id | Class | Instructor | Spots |
|----------|-------|------------|-------|
| C-001 | Morning Yoga | Priya Sharma | 20 |
| C-002 | Spin | Marcus Brown | 2 (easy to fill) |
| C-003 | Strength Training | Marcus Brown | 20 |
| C-004 | Evening Yoga | Priya Sharma | 20 |

## Run the automated tests

```
mvn test
```

There are 39 tests. The service tests use the in-memory repositories, so they need no database. `MongoRepositoryIntegrationTest` runs only when `MONGODB_URI` is set. It uses a separate database called `gym_booking_test` and deletes it afterwards, so the real data is never touched.

## Design in short

- Repository (required). The services use the interfaces `MemberRepository`, `FitnessClassRepository` and `BookingRepository`. The MongoDB classes and the in-memory classes implement them. `Main` is the only class that chooses one of them.
- Strategy. `BookingService` checks a list of `BookingRule` objects (`ValidMembershipRule`, `ClassOpenRule`, `NoDuplicateBookingRule`, `CapacityRule`).
- Observer. `ClassService` tells every `ClassCancelListener` when a class is cancelled. `BookingService` listens and marks the confirmed bookings of that class `CLASS_CANCELLED`.

## Project structure

```
pom.xml
README.md
src/main/java/comp371/gym
  Main.java, SampleData.java        wiring and demonstration data
  ui/                               ConsoleMenu
  service/                          MemberService, ClassService, BookingService, ClassCancelListener
  service/rules/                    BookingRule and the four rule classes
  domain/                           Member, FitnessClass, Booking
  repository/                       the three repository interfaces
  repository/memory/                in-memory implementations
  repository/mongo/                 MongoDB implementations and MongoConnection
src/test/java/comp371/gym           JUnit 5 tests
```
