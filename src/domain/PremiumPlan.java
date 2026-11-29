package domain;

import java.time.LocalDateTime;



public class PremiumPlan extends MembershipPlan {

   
    private double trainerFee;

    public PremiumPlan(String code, String name, int durationDays, double basePrice, double trainerFee) {
        super(code, name, durationDays, basePrice);
        setTrainerFee(trainerFee);
    }

    public double getTrainerFee() {
        return trainerFee;
    }


    public void setTrainerFee(double fee) {
        if (fee < 0) {
            throw new IllegalArgumentException("The trainer fee cannot be less trhan zero");
        }
        this.trainerFee = fee;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() + trainerFee;
    }

    @Override
    public boolean allowsAccessAt(LocalDateTime time) {
        return true; 
    }

    @Override
    public boolean includesTrainer() {
        return true;
    }

    @Override
    public String getType() {
        return "Premium";
    }
}
