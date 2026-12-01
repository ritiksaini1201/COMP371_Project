package comp371.gym.domain;

import java.time.LocalDate;

// a person who has a membership at the campus recreation center
// the membership status and the expiry date are kept inside Member
// because every member has exactly one membership in our scope
//
// it does not know about classes, bookings or MongoDB
public class Member {

    // the two membership statuses, kept as constants so a typo cannot hide in the code
    public static final String ACTIVE = "ACTIVE";
    public static final String SUSPENDED = "SUSPENDED";

    private final String memberId;      // for example M-001
    private String name;
    private String email;
    private String status;              // ACTIVE or SUSPENDED
    private LocalDate expiryDate;

    public Member(String memberId, String name, String email, String status, LocalDate expiryDate) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.status = status;
        this.expiryDate = expiryDate;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getStatus() { return status; }
    public LocalDate getExpiryDate() { return expiryDate; }

    // the membership is valid only when the status is ACTIVE and the expiry date has not passed
    // the membership is still valid on the expiry date itself, so the check is "not after"
    // today is passed in as a parameter so the tests can use any date they want
    public boolean hasValidMembership(LocalDate today) {
        return ACTIVE.equals(status) && !today.isAfter(expiryDate);
    }

    public boolean isExpired(LocalDate today) {
        return today.isAfter(expiryDate);
    }

    // returns false when the member is already suspended, so nothing changed
    public boolean suspend() {
        if (SUSPENDED.equals(status)) {
            return false;
        }
        status = SUSPENDED;
        return true;
    }

    // returns false when the member is already active, so nothing changed
    public boolean activate() {
        if (ACTIVE.equals(status)) {
            return false;
        }
        status = ACTIVE;
        return true;
    }

    // a renewal has to move the expiry date forward
    // returns false and changes nothing when the new date is not later than the old one
    public boolean renew(LocalDate newExpiryDate) {
        if (!newExpiryDate.isAfter(expiryDate)) {
            return false;
        }
        expiryDate = newExpiryDate;
        return true;
    }

    // the only fields that staff can edit after a member is registered
    public void updateContact(String newName, String newEmail) {
        this.name = newName;
        this.email = newEmail;
    }

    @Override
    public String toString() {
        return "Member{" + memberId + ", " + name + ", " + email + ", " + status + ", expires " + expiryDate + "}";
    }
}
