package main.java.com.airtribe.meditrack.entity;

import main.java.com.airtribe.meditrack.constants.Constants;
import main.java.com.airtribe.meditrack.interfaces.Payable;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Bill entity associated with an Appointment.
 * Implements Payable. Supports Strategy Pattern for billing calculation.
 */
public class Bill implements Payable, Serializable {

    private static final long serialVersionUID = 5L;

    private String billId;
    private String appointmentId;
    private String patientId;
    private double baseAmount;
    private double taxAmount;
    private double discount;
    private double totalAmount;
    private boolean paid;
    private LocalDateTime generatedAt;
    private BillingStrategy billingStrategy;

    // Strategy Pattern interface
    public interface BillingStrategy {
        double calculate(double baseAmount);
        String getName();
    }

    // Strategy: Standard billing
    public static class StandardBilling implements BillingStrategy {
        @Override
        public double calculate(double baseAmount) {
            return baseAmount;
        }
        @Override public String getName() { return "Standard"; }
    }

    // Strategy: Insurance billing (20% discount before tax)
    public static class InsuranceBilling implements BillingStrategy {
        private final double discountRate;
        public InsuranceBilling(double discountRate) { this.discountRate = discountRate; }
        @Override
        public double calculate(double baseAmount) {
            return baseAmount * (1 - discountRate);
        }
        @Override public String getName() { return "Insurance (" + (int)(discountRate*100) + "% off)"; }
    }

    // Strategy: Senior citizen billing (15% discount)
    public static class SeniorCitizenBilling implements BillingStrategy {
        @Override
        public double calculate(double baseAmount) {
            return baseAmount * 0.85;
        }
        @Override public String getName() { return "Senior Citizen (15% off)"; }
    }

    public Bill(String billId, String appointmentId, String patientId, double baseAmount) {
        this(billId, appointmentId, patientId, baseAmount, new StandardBilling());
    }

    public Bill(String billId, String appointmentId, String patientId,
                double baseAmount, BillingStrategy strategy) {
        this.billId          = billId;
        this.appointmentId   = appointmentId;
        this.patientId       = patientId;
        this.billingStrategy = strategy;
        this.paid            = false;
        this.generatedAt     = LocalDateTime.now();
        computeAmounts(baseAmount);
    }

    private void computeAmounts(double baseAmount) {
        double discounted  = billingStrategy.calculate(baseAmount);
        this.discount      = baseAmount - discounted;
        this.baseAmount    = discounted;
        this.taxAmount     = discounted * Constants.TAX_RATE;
        this.totalAmount   = Math.round((discounted + taxAmount) * 100.0) / 100.0;
    }

    // Getters
    public String getBillId()         { return billId; }
    public String getAppointmentId()  { return appointmentId; }
    public String getPatientId()      { return patientId; }
    public double getBaseAmount()     { return baseAmount; }
    public double getTaxAmount()      { return taxAmount; }
    public double getDiscount()       { return discount; }
    public double getTotalAmount()    { return totalAmount; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public BillingStrategy getBillingStrategy() { return billingStrategy; }

    public void markPaid() { this.paid = true; }

    @Override
    public double generateBill() { return totalAmount; }

    @Override
    public boolean isPaid() { return paid; }

    @Override
    public String toString() {
        return String.format(
                "Bill[%s] Appointment: %s | Patient: %s | Strategy: %s | Base: %.2f | Discount: %.2f | Tax: %.2f | Total: %.2f | Paid: %s",
                billId, appointmentId, patientId, billingStrategy.getName(),
                baseAmount, discount, taxAmount, totalAmount, paid ? "Yes" : "No");
    }
}

