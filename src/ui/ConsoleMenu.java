package ui;

import data.CsvExporter;
import data.GymDataStore;
import data.SampleData;
import domain.AccessRecord;
import domain.BasicPlan;
import domain.Gym;
import domain.Member;
import domain.Membership;
import domain.MembershipPlan;
import domain.MembershipStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PremiumPlan;
import domain.Report;
import domain.ReportGenerator;
import domain.Trainer;
import domain.TrainerAssignment;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;


public class ConsoleMenu {

    private Gym gym;
    private GymDataStore dataStore;
    private CsvExporter csvExporter;
    private ReportGenerator reportGenerator;
    private ConsoleInput input;

    public ConsoleMenu() {
        dataStore = new GymDataStore();
        csvExporter = new CsvExporter();
        reportGenerator = new ReportGenerator();
        input = new ConsoleInput();
    }

   
    public void start() {
        loadData();
        try {
            int option;
            do {
                System.out.println("\n========== " + gym.getName() + " - Staff menu (" + LocalDate.now() + ") ==========");
                System.out.println("1. Members");
                System.out.println("2. Trainers");
                System.out.println("3. Membership plans");
                System.out.println("4. Memberships and payments");
                System.out.println("5. Access control");
                System.out.println("6. Reports");
                System.out.println("7. Decision support");
                System.out.println("8. Save data");
                System.out.println("0. Save and exit");
                option = input.readInt("Option: ", 0, 8);
                switch (option) {
                    case 1 -> memberMenu();
                    case 2 -> trainerMenu();
                    case 3 -> planMenu();
                    case 4 -> membershipPaymentMenu();
                    case 5 -> accessMenu();
                    case 6 -> reportMenu();
                    case 7 -> decisionSupportMenu();
                    case 8 -> saveData();
                    default -> { }
                }
            } while (option != 0);
        } catch (IllegalStateException e) {
            System.out.println("\nEnd of input.");
        }
        saveData();
        System.out.println("Goodbye!");
    }

    private void memberMenu() {
        int option;
        do {
            System.out.println("\n--- MEMBERS ---");
            System.out.println("1. Register member");
            System.out.println("2. List members");
            System.out.println("3. Search by id or document");
            System.out.println("4. Edit member");
            System.out.println("5. Delete / deactivate member");
            System.out.println("6. Activate member");
            System.out.println("7. View memberships and trainer of a member");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 7);
                try {
                    switch (option) {
                        case 1 -> registerMember();
                        case 2 -> printList(gym.getMembers(), "There are no members.");
                        case 3 -> {
                            Member m = gym.findMemberById(input.readText("Id or document: "));
                            System.out.println(m == null ? "No member found." : m.describe());
                        }
                        case 4 -> editMember();
                        case 5 -> {
                            String id = input.readText("Id or document: ");
                            if (input.confirm("Are you sure?")) {
                                boolean deleted = gym.removeOrDeactivateMember(id);
                                System.out.println(deleted ? "Member deleted."
                                        : "The member has history, so it was DEACTIVATED.");
                            }
                        }
                        case 6 -> {
                            findMember().activate();
                            System.out.println("Member activated.");
                        }
                        case 7 -> showMemberDetail(findMember());
                        default -> { }
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            } while (option != 0);
    }

    private void registerMember() {
        String id = input.readText("Member id (example M004): ").toUpperCase();
        String document = input.readText("Document: ");
        String firstName = input.readText("First name: ");
        String lastName = input.readText("Last name: ");
        String email = input.readText("E-mail: ");
        Member m = new Member(id, document, firstName, lastName,  email, LocalDate.now());
        gym.registerMember(m);
        System.out.println("Member registered: " + m.describe());
    }

    private void editMember() {
        Member m = findMember();
        System.out.println(m.describe());
        System.out.println("Press Enter to keep the current value.");
        m.setEmail(input.readTextOrDefault("E-mail", m.getEmail()));
        System.out.println("Member updated: " + m.describe());
    }

    private void showMemberDetail(Member m) {
        System.out.println(m.describe());
        printList(m.getMemberships(), "The member has no memberships.");
        TrainerAssignment a = gym.getActiveAssignment(m);
        System.out.println("Trainer: " + (a == null ? "none" : a.getTrainer().getFullName()));
    }


    private void trainerMenu() {
        int option;
        do {
            System.out.println("\n--- TRAINERS ---");
            System.out.println("1. Register trainer");
            System.out.println("2. List trainers");
            System.out.println("3. Edit trainer");
            System.out.println("4. Delete / deactivate trainer");
            System.out.println("5. Assign trainer to a member");
            System.out.println("6. End the trainer of a member");
            System.out.println("7. Members of a trainer");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 7);
            try {
                switch (option) {
                    case 1 -> registerTrainer();
                    case 2 -> {
                        for (Trainer t : gym.getTrainers()) {
                            System.out.println(t.describe() + " | Clients now: " + gym.getActiveClientsCount(t));
                        }
                    }
                    case 3 -> editTrainer();
                    case 4 -> {
                        String id = input.readText("Trainer id: ");
                        if (input.confirm("Are you sure?")) {
                            boolean deleted = gym.removeOrDeactivateTrainer(id);
                            System.out.println(deleted ? "Trainer deleted."
                                    : "The trainer has assignments, so it was DEACTIVATED.");
                        }
                    }
                    case 5 -> {
                        String memberId = input.readText("Member id or document: ");
                        String trainerId = input.readText("Trainer id: ");
                        TrainerAssignment a = gym.assignTrainer(memberId, trainerId, LocalDate.now());
                        System.out.println("Assigned: " + a);
                    }
                    case 6 -> {
                        gym.endTrainerAssignment(input.readText("Member id or document: "), LocalDate.now());
                        System.out.println("Assignment ended.");
                    }
                    case 7 -> {
                        Trainer t = findTrainer();
                        printList(gym.getClientsOf(t), "The trainer has no members now.");
                    }
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }

    private void registerTrainer() {
        String id = input.readText("Trainer id (example T03): ");
        String document = input.readText("Document: ");
        String firstName = input.readText("First name: ");
        String lastName = input.readText("Last name: ");
        String email = input.readText("E-mail: ");;
        int max = input.readInt("Maximum clients (1-30): ", 1, 30);
        Trainer t = new Trainer(id, document, firstName, lastName, email, max);
        gym.registerTrainer(t);
        System.out.println("Trainer registered: " + t.describe());
    }

    private void editTrainer() {
        Trainer t = findTrainer();
        System.out.println(t.describe());
        System.out.println("Press Enter to keep the current value.");
        t.setEmail(input.readTextOrDefault("E-mail", t.getEmail()));
        String max = input.readTextOrDefault("Maximum clients", String.valueOf(t.getMaxClients()));
        t.setMaxClients(Integer.parseInt(max), gym.getActiveClientsCount(t));
        System.out.println("Trainer updated: " + t.describe());
    }

    

    private void planMenu() {
        int option;
        do {
            System.out.println("\n--- MEMBERSHIP PLANS ---");
            System.out.println("1. Add plan");
            System.out.println("2. List plans");
            System.out.println("3. Edit plan");
            System.out.println("4. Delete / deactivate plan");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 4);
            try {
                switch (option) {
                    case 1 -> addPlan();
                    case 2 -> printList(gym.getPlans(), "There are no plans.");
                    case 3 -> editPlan();
                    case 4 -> {
                        String code = input.readText("Plan code: ");
                        boolean deleted = gym.removeOrDeactivatePlan(code);
                        System.out.println(deleted ? "Plan deleted."
                                : "The plan was already sold, so it was DEACTIVATED (it cannot be sold any more).");
                    }
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }

    private void addPlan() {
        System.out.println("Type: 1. Basic (6-22 h)  2. Premium (24 h + trainer)");
        int type = input.readInt("Type: ", 1, 2);
        String code = input.readText("Code: ");
        String name = input.readText("Name: ");
        int days = input.readInt("Duration in days (1-365): ", 1, 365);
        double price = input.readDouble("Base price: ", 1);
        MembershipPlan plan;
        if (type == 1) {
            plan = new BasicPlan(code, name, days, price);
        } else {
            plan = new PremiumPlan(code, name, days, price, input.readDouble("Trainer fee: ", 0));
        }
        gym.addPlan(plan);
        System.out.println("Plan added: " + plan.describe());
    }

    private void editPlan() {
        MembershipPlan plan = gym.findPlanByCode(input.readText("Plan code: "));
        if (plan == null) {
            throw new IllegalArgumentException("Plan not found.");
        }
        System.out.println(plan.describe());
        System.out.println("Press Enter to keep the current value. Sold memberships keep their price.");
        plan.setName(input.readTextOrDefault("Name", plan.getName()));
        plan.setBasePrice(Double.parseDouble(input.readTextOrDefault("Base price",
                String.format("%.0f", plan.getBasePrice()))));
        if (plan instanceof PremiumPlan premium) {
            premium.setTrainerFee(Double.parseDouble(input.readTextOrDefault("Trainer fee",
                    String.format("%.0f", premium.getTrainerFee()))));
        }
        System.out.println("Plan updated: " + plan.describe());
    }


    private void membershipPaymentMenu() {
        int option;
        do {
            System.out.println("\n--- MEMBERSHIPS AND PAYMENTS ---");
            System.out.println("1. Sell membership");
            System.out.println("2. Renew membership");
            System.out.println("3. Register a payment");
            System.out.println("4. Check validity of a member");
            System.out.println("5. Membership and payment history of a member");
            System.out.println("6. Payments of a member by period");
            System.out.println("7. Filter memberships by status");
            System.out.println("8. Memberships expiring soon");
            System.out.println("9. Void a payment");
            System.out.println("10. Cancel a membership");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 10);
            try {
                switch (option) {
                    case 1 -> sellMembership(false);
                    case 2 -> sellMembership(true);
                    case 3 -> {
                        Membership ms = findMembership();
                        System.out.println(ms);
                        System.out.println("Balance: $" + String.format("%.0f", ms.getBalance()));
                        payMembership(ms);
                    }
                    case 4 -> checkValidity();
                    case 5 -> {
                        Member m = findMember();
                        for (Membership ms : m.getMemberships()) {
                            System.out.println(ms);
                            for (Payment p : ms.getPayments()) {
                                System.out.println("     payment: " + p);
                            }
                        }
                        if (m.getMemberships().isEmpty()) {
                            System.out.println("The member has no memberships.");
                        }
                    }
                    case 6 -> {
                        Member m = findMember();
                        LocalDate from = input.readDate("From");
                        LocalDate to = input.readDate("To");
                        showReport(reportGenerator.paymentsOfMember(m, from, to));
                    }
                    case 7 -> {
                        System.out.println("1. PENDING_PAYMENT  2. ACTIVE  3. EXPIRED  4. CANCELLED");
                        MembershipStatus status = MembershipStatus.values()[input.readInt("Status: ", 1, 4) - 1];
                        showReport(reportGenerator.membershipsByStatus(gym, status));
                    }
                    case 8 -> showReport(reportGenerator.expiringMemberships(gym,
                            input.readInt("Expiring in how many days? ", 0, 365), LocalDate.now()));
                    case 9 -> {
                        String id = input.readText("Payment id: ");
                        String reason = input.readText("Reason: ");
                        gym.voidPayment(id, reason);
                        System.out.println("Payment voided. It stays in the history.");
                    }
                    case 10 -> {
                        Membership ms = findMembership();
                        ms.cancel();
                        System.out.println("Membership cancelled: " + ms);
                    }
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }


    private void sellMembership(boolean renewal) {
        Member m = findMember();
        Membership last = m.getLastMembership();
        if (renewal && last == null) {
            throw new IllegalArgumentException("The member has no membership to renew. Use the sign-up option.");
        }
        if (!renewal && last != null) {
            throw new IllegalArgumentException("The member already had memberships. Use the renew option.");
        }
        if (renewal) {
            System.out.println("Last membership: " + last);
        }
        for (MembershipPlan p : gym.getPlans()) {
            if (p.isActive()) {
                System.out.println("  " + p.describe());
            }
        }
        String code = renewal ? input.readTextOrDefault("Plan code", last.getPlan().getCode())
                : input.readText("Plan code: ");
        LocalDate start = renewal ? gym.getRenewalStartDate(m.getId(), LocalDate.now())
                : input.readDateOrDefault("Start date", LocalDate.now());
        Membership ms = gym.sellMembership(m.getId(), code, start);
        System.out.println("Membership created: " + ms);
        payMembership(ms);
        System.out.println("New status: " + ms);
    }


    private void payMembership(Membership ms) {
        double amount = input.readDouble("Amount to pay (total $" + String.format("%.0f", ms.getBalance()) + "): ", 1);
        System.out.println("1. CASH  2. CARD  3. TRANSFER");
        PaymentMethod method = PaymentMethod.values()[input.readInt("Method: ", 1, 3) - 1];
        Payment p = gym.registerPayment(ms.getId(), amount, method);
        System.out.println("Payment registered: " + p);
    }

    private void checkValidity() {
        Member m = findMember();
        Membership active = m.getActiveMembership(LocalDate.now());
        if (active != null) {
            System.out.println("VALID: " + active);
            System.out.println("Days left: " + active.daysRemaining(LocalDate.now()));
        } else {
            Membership last = m.getLastMembership();
            System.out.println("NOT VALID. " + (last == null ? "The member has no memberships." : "Last: " + last));
        }
    }

 

    private void accessMenu() {
        int option;
        do {
            System.out.println("\n--- ACCESS CONTROL ---");
            System.out.println("1. Register entry (check-in)");
            System.out.println("2. Access history of a member");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 2);
            try {
                switch (option) {
                    case 1 -> {
                        String id = input.readText("Member id or document: ");
                        LocalDateTime time = LocalDateTime.now();
                        if (!input.confirm("Use the current date and time?")) {
                            time = input.readDate("Date").atTime(input.readInt("Hour (0-23): ", 0, 23), 0);
                        }
                        AccessRecord r = gym.checkIn(id, time);
                        System.out.println(r.isGranted() ? "ACCESS GRANTED: " + r.getReason()
                                : "ACCESS DENIED: " + r.getReason());
                    }
                    case 2 -> printList(gym.getAccessRecords(findMember()), "The member has no accesses.");
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }

  
    private void reportMenu() {
        int option;
        do {
            System.out.println("\n--- REPORTS AND CSV ---");
            System.out.println("1. Income by plan (period)");
            System.out.println("2. Clients by trainer");
            System.out.println("3. Members with pending balance");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 3);
            try {
                switch (option) {
                    case 1 -> showReport(reportGenerator.incomeByPlan(gym, readFrom(), readTo()));
                    case 2 -> showReport(reportGenerator.clientsByTrainer(gym));
                    case 3 -> showReport(reportGenerator.debtorMembers(gym));
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }

    private LocalDate readFrom() {
        return input.readDateOrDefault("From", LocalDate.now().withDayOfMonth(1));
    }

    private LocalDate readTo() {
        return input.readDateOrDefault("To", LocalDate.now());
    }



    private void decisionSupportMenu() {
        int option;
        do {
            System.out.println("\n--- DECISION SUPPORT ---");
            System.out.println("1. Memberships expiring soon (to call the members)");
            System.out.println("2. Expired memberships (members to win back)");
            System.out.println("3. Members with pending balance");
            System.out.println("0. Back");
            option = input.readInt("Option: ", 0, 3);
            try {
                switch (option) {
                    case 1 -> {
                        int days = input.readInt("Days ahead (1-60): ", 1, 60);
                        showReport(reportGenerator.expiringMemberships(gym, days, LocalDate.now()));
                    }
                    case 2 -> showReport(reportGenerator.membershipsByStatus(gym, MembershipStatus.EXPIRED));
                    case 3 -> showReport(reportGenerator.debtorMembers(gym));
                    default -> { }
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (option != 0);
    }

   
    private void showReport(Report report) {
        System.out.println("\n" + report.getTitle());
        if (report.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        System.out.println(String.join(" | ", report.getHeaders()));
        for (String[] row : report.getRows()) {
            System.out.println(String.join(" | ", row));
        }
        if (input.confirm("Export to CSV?")) {
            String file = "exports/" + report.getTitle().replaceAll("[^A-Za-z0-9-]+", "_") + ".csv";
            try {
                csvExporter.export(report, file);
                System.out.println("File saved: " + file);
            } catch (IOException e) {
                System.out.println("ERROR writing the file: " + e.getMessage());
            }
        }
    }

    
    private void printList(ArrayList<?> list, String emptyMessage) {
        if (list.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Object item : list) {
            System.out.println(item);
        }
    }

    private Member findMember() {
        Member m = gym.findMemberById(input.readText("Member id or document: "));
        if (m == null) {
            throw new IllegalArgumentException("Member not found.");
        }
        return m;
    }

    private Trainer findTrainer() {
        Trainer t = gym.findTrainerById(input.readText("Trainer id: "));
        if (t == null) {
            throw new IllegalArgumentException("Trainer not found.");
        }
        return t;
    }

    private Membership findMembership() {
        Membership ms = gym.findMembership(input.readText("Membership id: "));
        if (ms == null) {
            throw new IllegalArgumentException("Membership not found.");
        }
        return ms;
    }

    private void saveData() {
        try {
            dataStore.save(gym);
            System.out.println("Data saved in " + dataStore.getFilePath());
        } catch (IOException e) {
            System.out.println("ERROR saving: " + e.getMessage());
        }
    }

    private void loadData() {
        if (dataStore.exists()) {
            try {
                gym = dataStore.load();
                System.out.println("Data loaded from " + dataStore.getFilePath());
                return;
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("ERROR loading the data: " + e.getMessage());
            }
        }
        System.out.println("No saved data. Loading example data.");
        gym = SampleData.create();
    }
}
