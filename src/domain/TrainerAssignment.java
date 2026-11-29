package domain;

import java.io.Serializable;
import java.time.LocalDate;


public class TrainerAssignment implements Serializable {


    private Member member;
    private Trainer trainer;
    private LocalDate startDate;
    private LocalDate endDate;

    public TrainerAssignment(Member m, Trainer t, LocalDate start) {
        this.member = m;
        this.trainer = t;
        this.startDate = start;
    }

    public Member getMember() {
        return member;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return endDate == null;
    }

    public void end(LocalDate date) {
        if (!isActive()) {
            throw new IllegalStateException("The assignment already ended.");
        }
        this.endDate = date;
    }

}
