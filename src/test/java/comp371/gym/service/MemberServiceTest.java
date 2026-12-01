package comp371.gym.service;

import comp371.gym.domain.Member;
import comp371.gym.repository.MemberRepository;
import comp371.gym.repository.memory.InMemoryMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// tests for F1 Manage memberships
// the tests use the in-memory repository, so no database is needed
// a new repository and service are created before every test, so the tests do not affect each other
class MemberServiceTest {

    private MemberRepository memberRepository;
    private MemberService service;

    @BeforeEach
    void setUp() {
        memberRepository = new InMemoryMemberRepository();
        service = new MemberService(memberRepository);
    }

    // FR-1, a registered member is saved and starts as ACTIVE
    @Test
    void registerMemberSavesAnActiveMember() {
        Member member = service.registerMember("Maya Singh", "maya@ufv.ca", LocalDate.now().plusMonths(3));

        assertNotNull(member);
        assertEquals("M-001", member.getMemberId());
        assertEquals(Member.ACTIVE, member.getStatus());
        assertTrue(memberRepository.findById("M-001").isPresent());
    }

    // FR-1, rejection cases, nothing is saved when the details are not valid
    @Test
    void registerMemberRejectsBadDetails() {
        assertNull(service.registerMember("Maya Singh", "maya@ufv.ca", LocalDate.now().minusDays(1)));
        assertNull(service.registerMember(" ", "maya@ufv.ca", LocalDate.now().plusMonths(3)));
        assertNull(service.registerMember("Maya Singh", "", LocalDate.now().plusMonths(3)));

        assertEquals(0, memberRepository.findAll().size());
    }

    // each new member gets a different id
    @Test
    void eachNewMemberGetsADifferentId() {
        Member first = service.registerMember("A", "a@ufv.ca", LocalDate.now().plusMonths(1));
        Member second = service.registerMember("B", "b@ufv.ca", LocalDate.now().plusMonths(1));

        assertEquals("M-001", first.getMemberId());
        assertEquals("M-002", second.getMemberId());
    }

    // FR-2, suspend and activate change the status, and doing the same thing twice is refused
    @Test
    void suspendAndActivateChangeTheStatus() {
        service.registerMember("Maya Singh", "maya@ufv.ca", LocalDate.now().plusMonths(3));

        assertTrue(service.suspend("M-001"));
        assertEquals(Member.SUSPENDED, memberRepository.findById("M-001").get().getStatus());
        assertFalse(service.suspend("M-001"));

        assertTrue(service.activate("M-001"));
        assertEquals(Member.ACTIVE, memberRepository.findById("M-001").get().getStatus());
        assertFalse(service.activate("M-001"));
    }

    // FR-2, a renewal has to move the expiry date forward
    @Test
    void renewNeedsALaterDate() {
        LocalDate oldDate = LocalDate.now().plusMonths(1);
        service.registerMember("Maya Singh", "maya@ufv.ca", oldDate);

        assertFalse(service.renew("M-001", oldDate.minusDays(1)));
        assertEquals(oldDate, memberRepository.findById("M-001").get().getExpiryDate());

        assertTrue(service.renew("M-001", oldDate.plusMonths(6)));
        assertEquals(oldDate.plusMonths(6), memberRepository.findById("M-001").get().getExpiryDate());
    }

    // staff can correct the contact details, but not leave them empty
    @Test
    void updateContactChangesNameAndEmail() {
        service.registerMember("Maya Singh", "maya@ufv.ca", LocalDate.now().plusMonths(3));

        assertTrue(service.updateContact("M-001", "Maya S", "new@ufv.ca"));
        assertEquals("Maya S", memberRepository.findById("M-001").get().getName());
        assertEquals("new@ufv.ca", memberRepository.findById("M-001").get().getEmail());
        assertFalse(service.updateContact("M-001", "", "new@ufv.ca"));
    }

    // an id that does not exist is refused by every method
    @Test
    void unknownMemberIdsAreHandled() {
        assertFalse(service.suspend("M-099"));
        assertFalse(service.activate("M-099"));
        assertFalse(service.renew("M-099", LocalDate.now().plusYears(1)));
        assertFalse(service.updateContact("M-099", "A", "a@ufv.ca"));
    }

    // BR-1 edge case, the membership is still valid on the expiry date but not on the day after
    @Test
    void membershipIsValidOnTheExpiryDateButNotAfter() {
        LocalDate today = LocalDate.now();
        Member expiresToday = new Member("M-001", "A", "a@ufv.ca", Member.ACTIVE, today);
        Member expiredYesterday = new Member("M-002", "B", "b@ufv.ca", Member.ACTIVE, today.minusDays(1));
        Member suspended = new Member("M-003", "C", "c@ufv.ca", Member.SUSPENDED, today.plusMonths(1));

        assertTrue(expiresToday.hasValidMembership(today));
        assertFalse(expiredYesterday.hasValidMembership(today));
        assertFalse(suspended.hasValidMembership(today));
    }
}
