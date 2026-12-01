package comp371.gym.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import comp371.gym.domain.Booking;
import comp371.gym.repository.BookingRepository;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// MongoDB version of BookingRepository
// each booking is saved as one document in the bookings collection, for example
// { "_id": "B-0001", "memberId": "M-002", "classId": "C-002",
//   "bookedAt": "2026-12-01T19:40", "status": "CONFIRMED" }
// memberId and classId are only references, the member and the class are not copied into the booking
// bookings are never deleted, only the status changes
public class MongoBookingRepository implements BookingRepository {

    private static final String FIELD_ID = "_id";
    private static final String FIELD_MEMBER_ID = "memberId";
    private static final String FIELD_CLASS_ID = "classId";
    private static final String FIELD_BOOKED_AT = "bookedAt";
    private static final String FIELD_STATUS = "status";

    private final MongoCollection<Document> collection;

    public MongoBookingRepository(MongoDatabase database) {
        collection = database.getCollection("bookings");
    }

    // replaceOne with upsert, so saving a booking again with a new status replaces the stored one
    @Override
    public void save(Booking booking) {
        collection.replaceOne(
                Filters.eq(FIELD_ID, booking.getBookingId()),
                toDocument(booking),
                new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        Document document = collection.find(Filters.eq(FIELD_ID, bookingId)).first();
        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(toBooking(document));
    }

    @Override
    public List<Booking> findByMember(String memberId) {
        return findMany(Filters.eq(FIELD_MEMBER_ID, memberId));
    }

    @Override
    public List<Booking> findByClass(String classId) {
        return findMany(Filters.eq(FIELD_CLASS_ID, classId));
    }

    // read, an empty Document as the filter matches everything
    @Override
    public List<Booking> findAll() {
        return findMany(new Document());
    }

    private List<Booking> findMany(Bson filter) {
        List<Booking> bookings = new ArrayList<>();
        for (Document document : collection.find(filter)) {
            bookings.add(toBooking(document));
        }
        return bookings;
    }

    // Java to database
    private Document toDocument(Booking booking) {
        return new Document(FIELD_ID, booking.getBookingId())
                .append(FIELD_MEMBER_ID, booking.getMemberId())
                .append(FIELD_CLASS_ID, booking.getClassId())
                .append(FIELD_BOOKED_AT, booking.getBookedAt().toString())
                .append(FIELD_STATUS, booking.getStatus());
    }

    // database to Java
    private Booking toBooking(Document document) {
        return new Booking(
                document.getString(FIELD_ID),
                document.getString(FIELD_MEMBER_ID),
                document.getString(FIELD_CLASS_ID),
                LocalDateTime.parse(document.getString(FIELD_BOOKED_AT)),
                document.getString(FIELD_STATUS));
    }
}
