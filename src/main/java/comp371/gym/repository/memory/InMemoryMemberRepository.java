package comp371.gym.repository.memory;

import comp371.gym.domain.Member;
import comp371.gym.repository.MemberRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// in-memory version of MemberRepository
// it is used by the tests and by the --memory option, so no database is needed
// a LinkedHashMap is used so findAll returns the objects in the order they were saved
public class InMemoryMemberRepository implements MemberRepository {

    private final Map<String, Member> members = new LinkedHashMap<>();

    // map.put replaces the old object when the id already exists
    // this matches the replaceOne with upsert in the MongoDB version
    @Override
    public void save(Member member) {
        members.put(member.getMemberId(), member);
    }

    @Override
    public Optional<Member> findById(String id) {
        return Optional.ofNullable(members.get(id));
    }

    // a copy of the values is returned so nothing outside can change the real map
    @Override
    public List<Member> findAll() {
        return new ArrayList<>(members.values());
    }
}
