package comp371.gym.repository;

import comp371.gym.domain.Member;

import java.util.List;
import java.util.Optional;

// the storage methods that the services need for members
// the services only know this interface, so they never see MongoDB or a list
public interface MemberRepository {

    // saves a new member, or replaces the stored member that has the same id
    void save(Member member);

    // Optional.empty() means that no member has this id, so the method never returns null
    Optional<Member> findById(String memberId);

    List<Member> findAll();
}
