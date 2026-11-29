package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;


public class Membership implements Serializable {

    private String id;
    private Member member;
    private MembershipPlan plan;
    private LocalDate startDate;
    private LocalDate endDate;
    private double priceAtPurchase;
    private MembershipStatus status;
    private ArrayList<Payment> payments;

 
    public Membership(String id, Member m, MembershipPlan p, LocalDate start) {
        if (m == null || p == null || start == null) {
            throw new IllegalArgumentException("Member, plan and start date are required.");
        }
        this.id = id;
        this.member = m;
        this.plan = p;
        this.startDate = start;
        this.endDate = start.plusDays(p.getDurationDays() - 1);
        this.priceAtPurchase = p.calculatePrice();
        this.status = MembershipStatus.PENDING_PAYMENT;
        this.payments = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public double getPriceAtPurchase() {
        return priceAtPurchase;
    }

    public MembershipStatus getStatus() {
        return status;
    }


    public void addPayment(Payment p) {
        if (status == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("The membership is cancelled.");
        }
        payments.add(p);
    }

    public double getAmountPaid() {
        double total = 0;
        for (Payment p : payments) {
            if (p.isValid()) {
                total += p.getAmount();
            }
        }
        return total;
    }


    public double getBalance() {
        return priceAtPurchase - getAmountPaid();
    }

    public boolean isPaid() {
        return getBalance() <= 0;
}   
    public boolean isActiveOn(LocalDate date) {
        return status != MembershipStatus.CANCELLED && isPaid() 
            && !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public long daysRemaining(LocalDate date) {
        return ChronoUnit.DAYS.between(date, endDate);
    }


    public void cancel() {
        if (status == MembershipStatus.CANCELLED) {
            throw new IllegalStateException("The membership is already cancelled.");
        }
        status = MembershipStatus.CANCELLED;
    }

    public ArrayList<Payment> getPayments() {
        return payments;
    }
    public void updateStatus(LocalDate today) {
        if (status == MembershipStatus.CANCELLED) {
        return;
        }
        if (today.isAfter(endDate)) {
            status = MembershipStatus.EXPIRED;
        } else if (!isPaid()) {
            status = MembershipStatus.PENDING_PAYMENT;
        } else {
            status = MembershipStatus.ACTIVE;
        }
    }

    @Override
    public String toString() {
        return id + " | " + member.getFullName() + " | " + plan.getName() + " | " + startDate + " to " + endDate
                + " | " + status + " | Paid $" + String.format("%.0f", getAmountPaid()) + " of $"
                + String.format("%.0f", priceAtPurchase);
    }
}
