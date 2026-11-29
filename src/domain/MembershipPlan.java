package domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class MembershipPlan implements Serializable {


    private String code;
    private String name;
    private int durationDays;
    private double basePrice;
    private boolean active;



    public MembershipPlan(String code, String name, int durationDays, double basePrice) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("The plan code is required.");
        }
        if (durationDays < 1 || durationDays > 365) {
            throw new IllegalArgumentException("The duration must be between 1 and 365 days.");
        }
        this.code = code.toUpperCase();
        this.durationDays = durationDays;
        setName(name);
        setBasePrice(basePrice);
        this.active = true;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

   
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("The plan name is required.");
        }
        this.name = name;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public double getBasePrice() {
        return basePrice;
    }


    public void setBasePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("The price must be greater than zero.");
        }
        this.basePrice = price;
    }

    public boolean isActive() {
        return active;
    }


    public void deactivate() {
        active = false;
    }

   
    public abstract double calculatePrice();


    public abstract boolean allowsAccessAt(LocalDateTime time);

    public boolean includesTrainer() {
        return false;
    }

    
    public abstract String getType();

   
    public String describe() {
        return code + " | " + name + " (" + getType() + ") | " + durationDays + " days | Price: $"
                + String.format("%.0f", calculatePrice()) + (includesTrainer() ? " | Trainer included" : "")
                + " | " + (active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    public String toString() {
        return describe();
    }
}
