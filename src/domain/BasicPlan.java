package domain;

import java.time.LocalDateTime;


public class BasicPlan extends MembershipPlan {


    public static final int OPEN_HOUR = 6;
    public static final int CLOSE_HOUR = 22;

    public BasicPlan(String code, String name, int durationDays, double basePrice) {
        super(code, name, durationDays, basePrice);
    }
    
    @Override
    public String getType() {
        return "Basic";
    }

    @Override
    public double calculatePrice() {
        return getBasePrice();
    }

    @Override
    public boolean allowsAccessAt(LocalDateTime time) {
        int hour = time.getHour();
        return hour >= OPEN_HOUR && hour < CLOSE_HOUR;
    }


}
