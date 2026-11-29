package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;


public class Gym implements Serializable {


    private String name;
    private ArrayList<Member> members;
    private ArrayList<Trainer> trainers;
    private ArrayList<MembershipPlan> plans;
    private ArrayList<AccessRecord> accessLog;
    private ArrayList<TrainerAssignment> assignments;
    private int paymentSeq;

    public Gym(String name) {
        this.name = name;
        members = new ArrayList<>();
        trainers = new ArrayList<>();
        plans = new ArrayList<>();
        accessLog = new ArrayList<>();
        assignments = new ArrayList<>();
    }

    public String getName() {
        return name;
    }
 
   public void registerMember(Member m) {
    if (findMemberById(m.getId()) != null) {
        throw new IllegalArgumentException("There is already a member with id " + m.getId());
    }
    if (findMemberById(m.getDocumentId()) != null) {
        throw new IllegalArgumentException("There is already a member with document " + m.getDocumentId());
    }
    members.add(m);
}

    public Member findMemberById(String id) {
        for (Member m : members) {
            if (m.getId().equals(id) || m.getDocumentId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    private Member getMemberOrError(String id) {
        Member m = findMemberById(id);
        if (m == null) {
            throw new IllegalArgumentException("Member not found: " + id);
        }
        return m;
    }

    public ArrayList<Member> getMembers() {
        return members;
    }

    public boolean removeOrDeactivateMember(String id) {
        Member m = getMemberOrError(id);
        boolean hasAccesses = !getAccessRecords(m).isEmpty();
        boolean hasAssignments = false;
        for (TrainerAssignment a : assignments) {
            if (a.getMember() == m) {
                hasAssignments = true;
                if (a.isActive()) {
                    a.end(LocalDate.now());
                }
            }
        }
        if (!hasAccesses && !hasAssignments) {
            members.remove(m);
            return true;
        }
        m.deactivate();
        return false;
    }


    public void registerTrainer(Trainer t) {
        if (findTrainerById(t.getId()) != null) {
            throw new IllegalArgumentException("There is already a trainer with id " + t.getId());
        }
        trainers.add(t);
    }


    public Trainer findTrainerById(String id) {
        for (Trainer t : trainers) {
            if (t.getId().equals(id) || t.getDocumentId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public ArrayList<Trainer> getTrainers() {
        return trainers;
    }


    public boolean removeOrDeactivateTrainer(String id) {
        Trainer t = findTrainerById(id);
        if (t == null) {
            throw new IllegalArgumentException("Trainer not found: " + id);
        }
        boolean hasAssignments = false;
        for (TrainerAssignment a : assignments) {
            if (a.getTrainer() == t) {
                hasAssignments = true;
                if (a.isActive()) {
                    a.end(LocalDate.now());
                }
            }
        }
        if (!hasAssignments) {
            trainers.remove(t);
            return true;
        }
        t.deactivate();
        return false;
    }


    public void addPlan(MembershipPlan p) {
        if (findPlanByCode(p.getCode()) != null) {
            throw new IllegalArgumentException("There is already a plan with code " + p.getCode());
        }
        plans.add(p);
    }


    public MembershipPlan findPlanByCode(String code) {
        for (MembershipPlan p : plans) {
            if (p.getCode().equals(code)) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<MembershipPlan> getPlans() {
        return plans;
    }

  
    public boolean isPlanInUse(MembershipPlan p) {
        for (Membership ms : getAllMemberships()) {
            if (ms.getPlan() == p) {
                return true;
        }
    }
        return false;
    }
   
    public boolean removeOrDeactivatePlan(String code) {
        MembershipPlan p = findPlanByCode(code);
        if (p == null) {
            throw new IllegalArgumentException("Plan not found: " + code);
        }
        if (!isPlanInUse(p)) {
            plans.remove(p);
            return true;
        }
        p.deactivate();
        return false;
    }

    public Payment registerPayment(String membershipId, double amount, PaymentMethod method) {
        return registerPayment(membershipId, amount, method, LocalDate.now());
    }

    
    public Payment registerPayment(String membershipId, double amount, PaymentMethod method, LocalDate date) {
        Membership ms = findMembership(membershipId);
        if (ms == null) {
            throw new IllegalArgumentException("Membership not found: " + membershipId);
        }
        Payment p = new Payment(String.format("P%03d", paymentSeq + 1), amount, date, method);
        ms.addPayment(p);
        paymentSeq++;
        ms.updateStatus(LocalDate.now());
        return p;
    }

   
    public void voidPayment(String paymentId, String reason) {
        for (Membership ms : getAllMemberships()) {
            for (Payment p : ms.getPayments()) {
                if (p.getId().equalsIgnoreCase(paymentId)) {
                    p.voidPayment();
                    ms.updateStatus(LocalDate.now());
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Payment not found: " + paymentId);
    }

    
    public Membership findMembership(String membershipId) {
        for (Membership ms : getAllMemberships()) {
            if (ms.getId().equals(membershipId)) {
                return ms;
            }
        }
        return null;
    }

 
    public ArrayList<Membership> getAllMemberships() {
        ArrayList<Membership> result = new ArrayList<>();
        for (Member m : members) {
            for (Membership ms : m.getMemberships()) {
                ms.updateStatus(LocalDate.now());
                result.add(ms);
            }
        }
        return result;
    }


    public AccessRecord checkIn(String memberId, LocalDateTime time) {
        Member m = getMemberOrError(memberId);
        boolean granted = false;
        String reason;
        Membership ms = m.getActiveMembership(time.toLocalDate());
        if (!m.isActive()) {
            reason = "Inactive member";
        } else if (ms == null) {
            Membership last = m.getLastMembership();
            if (last == null) {
                reason = "No membership";
            } else if (!last.isPaid()) {
                reason = "Membership " + last.getId() + " has a balance of $" + String.format("%.0f", last.getBalance());
            } else if (time.toLocalDate().isAfter(last.getEndDate())) {
                reason = "Membership " + last.getId() + " expired on " + last.getEndDate();
            } else {
                reason = "Membership " + last.getId() + " starts on " + last.getStartDate();
            }
        } else if (!ms.getPlan().allowsAccessAt(time)) {
            reason = "Plan " + ms.getPlan().getType() + " does not allow access at this time";
        } else {
            granted = true;
            reason = "OK - " + ms.getPlan().getName() + " until " + ms.getEndDate();
        }
        AccessRecord record = new AccessRecord(String.format("A%04d", accessLog.size() + 1), m, time, granted, reason);
        accessLog.add(record);
        return record;
    }


    public TrainerAssignment assignTrainer(String memberId, String trainerId, LocalDate date) {
        Member m = getMemberOrError(memberId);
        Trainer t = findTrainerById(trainerId);
        if (t == null) {
            throw new IllegalArgumentException("Trainer not found: " + trainerId);
        }
        Membership ms = m.getActiveMembership(date);
        if (ms == null || !ms.getPlan().includesTrainer()) {
            throw new IllegalArgumentException("The member needs an active plan that includes a trainer.");
        }
        if (!t.canAcceptClient(getActiveClientsCount(t))) {
            throw new IllegalArgumentException("The trainer is inactive or has no free places.");
        }
        TrainerAssignment current = getActiveAssignment(m);
        if (current != null) {
            if (current.getTrainer() == t) {
                throw new IllegalArgumentException("The member already has this trainer.");
            }
            current.end(date);
        }
        TrainerAssignment a = new TrainerAssignment(m, t, date);
        assignments.add(a);
        return a;
    }

    public void endTrainerAssignment(String memberId, LocalDate date) {
        TrainerAssignment a = getActiveAssignment(getMemberOrError(memberId));
        if (a == null) {
            throw new IllegalArgumentException("The member has no trainer.");
        }
        a.end(date);
    }

    public ArrayList<AccessRecord> getAccessRecords(Member m) {
        ArrayList<AccessRecord> result = new ArrayList<>();
        for (AccessRecord r : accessLog) {
            if (r.getMember() == m) {
                result.add(r);
        }
    }
        return result;
    }
    public TrainerAssignment getActiveAssignment(Member m) {
        for (TrainerAssignment a : assignments) {
            if (a.getMember() == m && a.isActive()) {
                return a;
            }
        }
        return null;
    }

    public int getActiveClientsCount(Trainer t) {
        return getClientsOf(t).size();
    }

    public LocalDate getRenewalStartDate(String memberId, LocalDate today) {
        Membership last = getMemberOrError(memberId).getLastMembership();
        if (last == null || last.getEndDate().isBefore(today)) {
            return today;
        }
        return last.getEndDate().plusDays(1);
    }
    public Membership sellMembership(String memberId, String planCode, LocalDate start) {
        Member m = getMemberOrError(memberId);
        MembershipPlan p = findPlanByCode(planCode);
            if (!m.isActive()) {
                throw new IllegalArgumentException("The member is inactive.");
            }
            if (p == null || !p.isActive()) {
                throw new IllegalArgumentException("The plan does not exist or is not sold any more.");
            }
            LocalDate end = start.plusDays(p.getDurationDays() - 1);
            for (Membership other : m.getMemberships()) {
                boolean overlaps = !start.isAfter(other.getEndDate()) && !end.isBefore(other.getStartDate());
                if (other.getStatus() != MembershipStatus.CANCELLED && overlaps) {
                    throw new IllegalArgumentException("The dates overlap membership " + other.getId());
                }
            }
            Membership ms = new Membership(String.format("MS%03d", getAllMemberships().size() + 1), m, p, start);
            m.addMembership(ms);
            return ms;
    }


    
    public ArrayList<Member> getClientsOf(Trainer t) {
        ArrayList<Member> result = new ArrayList<>();
        for (TrainerAssignment a : assignments) {
            if (a.getTrainer() == t && a.isActive()) {
                result.add(a.getMember());
            }
        }
        return result;
    }

    public ArrayList<TrainerAssignment> getAssignments() {
        return assignments;
    }
}
