package domain;

import java.time.LocalDate;



public class ReportGenerator {

    public Report incomeByPlan(Gym gym, LocalDate from, LocalDate to) {
        Report report = new Report("Income by plan " + from + " to " + to,
                new String[] { "plan", "type", "memberships_sold", "total_sold", "total_collected" });
        for (MembershipPlan p : gym.getPlans()) {
            int count = 0;
            double sold = 0;
            double collected = 0;
            for (Membership ms : gym.getAllMemberships()) {
                if (ms.getPlan() == p && ms.getStatus() != MembershipStatus.CANCELLED
                        && isBetween(ms.getStartDate(), from, to)) {
                    count++;
                    sold += ms.getPriceAtPurchase();
                    collected += ms.getAmountPaid();
                }
            }
            report.addRow(new String[] { p.getName(), p.getType(), String.valueOf(count), money(sold),
                    money(collected) });
        }
        return report;
    }

    public Report expiringMemberships(Gym gym, int days, LocalDate today) {
        Report report = new Report("Memberships expiring in the next " + days + " days",
                new String[] { "membership", "member", "plan", "end_date", "days_left" });
        for (Membership ms : gym.getAllMemberships()) {
            long left = ms.daysRemaining(today);
            if (ms.getStatus() == MembershipStatus.ACTIVE && left >= 0 && left <= days) {
                report.addRow(new String[] { ms.getId(), ms.getMember().getFullName(),
                        ms.getPlan().getName(), ms.getEndDate().toString(), String.valueOf(left) });
            }
        }
        return report;
    }

   
    
    public Report clientsByTrainer(Gym gym) {
        Report report = new Report("Clients by trainer",
                new String[] { "trainer_id", "trainer", "active_clients", "max_clients" });
        for (Trainer t : gym.getTrainers()) {
            report.addRow(new String[] { t.getId(), t.getFullName(),
                    String.valueOf(gym.getActiveClientsCount(t)), String.valueOf(t.getMaxClients()) });
        }
        return report;
    }

    public Report debtorMembers(Gym gym) {
        Report report = new Report("Members with pending balance",
                new String[] { "membership", "member", "price", "paid", "balance" });
        for (Membership ms : gym.getAllMemberships()) {
            if (ms.getStatus() != MembershipStatus.CANCELLED && !ms.isPaid()) {
                report.addRow(new String[] { ms.getId(), ms.getMember().getFullName(),
                        money(ms.getPriceAtPurchase()), money(ms.getAmountPaid()), money(ms.getBalance()) });
            }
        }
        return report;
    }

    /** Payments of one member in a period. */
    public Report paymentsOfMember(Member m, LocalDate from, LocalDate to) {
        Report report = new Report("Payments of " + m.getFullName() + " " + from + " to " + to,
                new String[] { "payment", "date", "membership", "amount", "method", "status" });
        for (Membership ms : m.getMemberships()) {
            for (Payment p : ms.getPayments()) {
                if (isBetween(p.getDate(), from, to)) {
                    report.addRow(new String[] { p.getId(), p.getDate().toString(), ms.getId(), money(p.getAmount()),
                            p.getMethod().toString(), p.getStatus().toString() });
                }
            }
        }
        return report;
    }

    /** Memberships with a given status. */
    public Report membershipsByStatus(Gym gym, MembershipStatus status) {
        Report report = new Report("Memberships with status " + status,
                new String[] { "membership", "member", "plan", "start_date", "end_date", "balance" });
        for (Membership ms : gym.getAllMemberships()) {
            if (ms.getStatus() == status) {
                report.addRow(new String[] { ms.getId(), ms.getMember().getFullName(), ms.getPlan().getName(),
                        ms.getStartDate().toString(), ms.getEndDate().toString(), money(ms.getBalance()) });
            }
        }
        return report;
    }

    /** Returns true if the date is between from and to (both included). */
    private boolean isBetween(LocalDate date, LocalDate from, LocalDate to) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    /** Formats money without decimals. */
    private String money(double value) {
        return String.format("%.0f", value);
    }
}
