package comp371.gym.repository.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import comp371.gym.domain.Member;
import comp371.gym.repository.MemberRepository;
import org.bson.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// MongoDB version of MemberRepository
// all the MongoDB driver code for members is in this class only
// so MemberService never sees Document or Filters
// each member is saved as one document in the members collection, for example
// { "_id": "M-001", "name": "Maya Singh", "email": "maya.singh@student.ufv.ca",
//   "status": "ACTIVE", "expiryDate": "2027-03-26" }
// the memberId is used as the _id field because MongoDB already keeps _id unique
public class MongoMemberRepository implements MemberRepository {

    // field names are kept in one place so a typo cannot hide in the code below
    private static final String FIELD_ID = "_id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_EMAIL = "email";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_EXPIRY_DATE = "expiryDate";

    private final MongoCollection<Document> collection;

    public MongoMemberRepository(MongoDatabase database) {
        collection = database.getCollection("members");
    }

    // replaceOne with upsert is used instead of insertOne
    // upsert means replace the document if it exists and insert it if it does not
    // this matches map.put in InMemoryMemberRepository, which also overwrites
    @Override
    public void save(Member member) {
        collection.replaceOne(
                Filters.eq(FIELD_ID, member.getMemberId()),
                toDocument(member),
                new ReplaceOptions().upsert(true));
    }

    // first() gives the first matching document or null when nothing matches
    @Override
    public Optional<Member> findById(String memberId) {
        Document document = collection.find(Filters.eq(FIELD_ID, memberId)).first();
        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(toMember(document));
    }

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        for (Document document : collection.find()) {
            members.add(toMember(document));
        }
        return members;
    }

    // turns a Member object into a MongoDB document (Java to database)
    // the date is saved as text in the ISO format, for example 2027-03-26
    private Document toDocument(Member member) {
        return new Document(FIELD_ID, member.getMemberId())
                .append(FIELD_NAME, member.getName())
                .append(FIELD_EMAIL, member.getEmail())
                .append(FIELD_STATUS, member.getStatus())
                .append(FIELD_EXPIRY_DATE, member.getExpiryDate().toString());
    }

    // turns a MongoDB document back into a Member object (database to Java)
    private Member toMember(Document document) {
        return new Member(
                document.getString(FIELD_ID),
                document.getString(FIELD_NAME),
                document.getString(FIELD_EMAIL),
                document.getString(FIELD_STATUS),
                LocalDate.parse(document.getString(FIELD_EXPIRY_DATE)));
    }
}
