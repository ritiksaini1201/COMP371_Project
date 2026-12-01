package comp371.gym.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import comp371.gym.domain.FitnessClass;
import comp371.gym.repository.FitnessClassRepository;
import org.bson.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// MongoDB version of FitnessClassRepository
// each class is saved as one document in the classes collection, for example
// { "_id": "C-002", "name": "Spin", "instructorName": "Marcus Brown",
//   "startTime": "2026-12-04T17:00", "capacity": 2, "status": "SCHEDULED" }
// the number of spots left is not saved
// it is counted from the confirmed bookings, so it cannot drift out of sync
public class MongoFitnessClassRepository implements FitnessClassRepository {

    private static final String FIELD_ID = "_id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_INSTRUCTOR_NAME = "instructorName";
    private static final String FIELD_START_TIME = "startTime";
    private static final String FIELD_CAPACITY = "capacity";
    private static final String FIELD_STATUS = "status";

    private final MongoCollection<Document> collection;

    public MongoFitnessClassRepository(MongoDatabase database) {
        collection = database.getCollection("classes");
    }

    // replaceOne with upsert, the same idea as in MongoMemberRepository
    @Override
    public void save(FitnessClass fitnessClass) {
        collection.replaceOne(
                Filters.eq(FIELD_ID, fitnessClass.getClassId()),
                toDocument(fitnessClass),
                new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<FitnessClass> findById(String classId) {
        Document document = collection.find(Filters.eq(FIELD_ID, classId)).first();
        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(toClass(document));
    }

    @Override
    public List<FitnessClass> findAll() {
        List<FitnessClass> classes = new ArrayList<>();
        for (Document document : collection.find()) {
            classes.add(toClass(document));
        }
        return classes;
    }

    // Java to database, the start time is saved as ISO text, for example 2026-12-04T17:00
    private Document toDocument(FitnessClass fitnessClass) {
        return new Document(FIELD_ID, fitnessClass.getClassId())
                .append(FIELD_NAME, fitnessClass.getName())
                .append(FIELD_INSTRUCTOR_NAME, fitnessClass.getInstructorName())
                .append(FIELD_START_TIME, fitnessClass.getStartTime().toString())
                .append(FIELD_CAPACITY, fitnessClass.getCapacity())
                .append(FIELD_STATUS, fitnessClass.getStatus());
    }

    // database to Java
    private FitnessClass toClass(Document document) {
        return new FitnessClass(
                document.getString(FIELD_ID),
                document.getString(FIELD_NAME),
                document.getString(FIELD_INSTRUCTOR_NAME),
                LocalDateTime.parse(document.getString(FIELD_START_TIME)),
                document.getInteger(FIELD_CAPACITY),
                document.getString(FIELD_STATUS));
    }
}
