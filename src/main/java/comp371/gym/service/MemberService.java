package comp371.gym.service;

import comp371.gym.domain.Member;
import comp371.gym.repository.MemberRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// F1 Manage memberships, this is what the gym staff use
//
// methods that create something return the new object, or null when the details were not valid
// methods that change something return true when it worked and false when it did not
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    // FR-1, a new membership starts as ACTIVE
    public Member registerMember(String name, String email, LocalDate expiryDate) {
        if (name.isBlank() || email.isBlank()) {
            System.out.println("Registration rejected: name and email are required.");
            return null;
        }
        if (!expiryDate.isAfter(LocalDate.now())) {
            System.out.println("Registration rejected: the expiry date must be in the future.");
            return null;
        }
        // nothing is ever deleted, so the number of members plus one is always a new number
        String memberId = String.format("M-%03d", memberRepository.findAll().size() + 1);
        Member member = new Member(memberId, name, email, Member.ACTIVE, expiryDate);
        memberRepository.save(member);
        System.out.println("Registered " + name + " as " + memberId + ".");
        return member;
    }

    // FR-2
    public boolean suspend(String memberId) {
        Optional<Member> found = memberRepository.findById(memberId);
        if (found.isEmpty()) {
            System.out.println("No member found with id " + memberId + ".");
            return false;
        }
        Member member = found.get();
        if (!member.suspend()) {
            System.out.println("This membership is already suspended.");
            return false;
        }
        memberRepository.save(member);
        System.out.println("Membership for " + member.getName() + " is now suspended.");
        return true;
    }

    // FR-2
    public boolean activate(String memberId) {
        Optional<Member> found = memberRepository.findById(memberId);
        if (found.isEmpty()) {
            System.out.println("No member found with id " + memberId + ".");
            return false;
        }
        Member member = found.get();
        if (!member.activate()) {
            System.out.println("This membership is already active.");
            return false;
        }
        memberRepository.save(member);
        System.out.println("Membership for " + member.getName() + " is now active.");
        return true;
    }

    // FR-2, the new date has to be later than the old one
    public boolean renew(String memberId, LocalDate newExpiryDate) {
        Optional<Member> found = memberRepository.findById(memberId);
        if (found.isEmpty()) {
            System.out.println("No member found with id " + memberId + ".");
            return false;
        }
        Member member = found.get();
        if (!member.renew(newExpiryDate)) {
            System.out.println("The new expiry date must be later than " + member.getExpiryDate() + ".");
            return false;
        }
        memberRepository.save(member);
        System.out.println("Membership for " + member.getName() + " now expires on " + newExpiryDate + ".");
        return true;
    }

    // staff can correct the name and the email of a member
    public boolean updateContact(String memberId, String newName, String newEmail) {
        Optional<Member> found = memberRepository.findById(memberId);
        if (found.isEmpty()) {
            System.out.println("No member found with id " + memberId + ".");
            return false;
        }
        if (newName.isBlank() || newEmail.isBlank()) {
            System.out.println("Update rejected: name and email are required.");
            return false;
        }
        Member member = found.get();
        member.updateContact(newName, newEmail);
        memberRepository.save(member);
        System.out.println("Contact details updated for " + memberId + ".");
        return true;
    }

    public Optional<Member> findMember(String memberId) {
        return memberRepository.findById(memberId);
    }

    public List<Member> listMembers() {
        return memberRepository.findAll();
    }
}
