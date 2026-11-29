package domain;

import java.io.Serializable;
import java.time.LocalDateTime;


public class AccessRecord implements Serializable {


    private String id;
    private Member member;
    private LocalDateTime dateTime;
    private boolean granted;
    private String reason;

    public AccessRecord(String id, Member m, LocalDateTime dt, boolean granted, String reason) {
        this.id = id;
        this.member = m;
        this.dateTime = dt;
        this.granted = granted;
        this.reason = reason;
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public boolean isGranted() {
        return granted;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return id + " | " + dateTime.toLocalDate() + " " + dateTime.toLocalTime().withSecond(0).withNano(0) + " | "
                + member.getFullName() + " | " + (granted ? "GRANTED" : "DENIED") + " | " + reason;
    }
}
