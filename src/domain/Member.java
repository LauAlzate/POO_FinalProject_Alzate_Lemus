package domain;

import java.time.LocalDate;
import java.util.ArrayList;

public class Member extends Person {

    private LocalDate registrationDate;
    private ArrayList<Membership> memberships;


    public Member(String id, String documentId, String firstName, String lastName,  String email,
            LocalDate registrationDate) {
        super(id, documentId, firstName, lastName,  email);
        if ( registrationDate == null) {
            throw new IllegalArgumentException("registration date is required.");
        }
        this.registrationDate = registrationDate;
        this.memberships = new ArrayList<>();
    }

   
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }



    public void addMembership(Membership ms) {
        memberships.add(ms);
    }

    public Membership getActiveMembership(LocalDate date) {
        for (Membership ms : memberships) {
            if (ms.isActiveOn(date)) {
                return ms;
            }
        }
        return null;
    }

    
    public boolean hasActiveMembership(LocalDate date) {
        return getActiveMembership(date) != null;
    }


    public ArrayList<Membership> getMemberships() {
        return memberships;
    }

    public Membership getLastMembership() {
        Membership last = null;
        for (Membership ms : memberships) {
            if (ms.getStatus() != MembershipStatus.CANCELLED
                && (last == null || ms.getEndDate().isAfter(last.getEndDate()))) {
            last = ms;
        }
    }
        return last;
    }


    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public String describe() {
        return super.describe() + " | Registered: " + registrationDate;
    }
}
