package domain;

import java.io.Serializable;
import java.time.LocalDate;


public class Payment implements Serializable {


    private String id;
    private double amount;
    private LocalDate date;
    private PaymentMethod method;
    private PaymentStatus status;



    public Payment(String id, double amount, LocalDate date, PaymentMethod method) {
        if (amount <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        if (date == null || method == null) {
            throw new IllegalArgumentException("Date and method are required.");
        }
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.method = method;
        this.status = PaymentStatus.VALID;
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }


    public boolean isValid() {
        return status == PaymentStatus.VALID;
    }

   
    public void voidPayment() {
        if (!isValid()) {
            throw new IllegalStateException("The payment is not valid.");
        }
        this.status = PaymentStatus.VOIDED;
    }

    @Override
    public String toString() {
        return id + " | " + date + " | $" + String.format("%.0f", amount) + " | " + method + " | " + status;
    }
}
