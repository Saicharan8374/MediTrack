package main.java.com.airtribe.meditrack.entity;

import java.time.LocalDateTime;

/**
 * Immutable BillSummary — final class, final fields, no setters.
 * Thread-safe by design.
 */
public final class BillSummary {

    private final String summaryId;
    private final String patientId;
    private final int totalAppointments;
    private final double totalBaseAmount;
    private final double totalDiscount;
    private final double totalTax;
    private final double grandTotal;
    private final LocalDateTime generatedAt;

    /**
     * All-args constructor — only way to set fields.
     */
    public BillSummary(String summaryId, String patientId, int totalAppointments,
                       double totalBaseAmount, double totalDiscount,
                       double totalTax, double grandTotal) {
        this.summaryId           = summaryId;
        this.patientId           = patientId;
        this.totalAppointments   = totalAppointments;
        this.totalBaseAmount     = Math.round(totalBaseAmount * 100.0) / 100.0;
        this.totalDiscount       = Math.round(totalDiscount * 100.0) / 100.0;
        this.totalTax            = Math.round(totalTax * 100.0) / 100.0;
        this.grandTotal          = Math.round(grandTotal * 100.0) / 100.0;
        this.generatedAt         = LocalDateTime.now(); // immutable snapshot
    }

    // Only getters — no setters
    public String getSummaryId()           { return summaryId; }
    public String getPatientId()           { return patientId; }
    public int getTotalAppointments()      { return totalAppointments; }
    public double getTotalBaseAmount()     { return totalBaseAmount; }
    public double getTotalDiscount()       { return totalDiscount; }
    public double getTotalTax()            { return totalTax; }
    public double getGrandTotal()          { return grandTotal; }
    public LocalDateTime getGeneratedAt()  { return generatedAt; }

    @Override
    public String toString() {
        return String.format(
                "=== Bill Summary [%s] ===\n" +
                        "  Patient ID        : %s\n" +
                        "  Appointments      : %d\n" +
                        "  Base Amount       : ₹%.2f\n" +
                        "  Total Discount    : ₹%.2f\n" +
                        "  Total Tax (18%%)  : ₹%.2f\n" +
                        "  Grand Total       : ₹%.2f\n" +
                        "  Generated At      : %s",
                summaryId, patientId, totalAppointments,
                totalBaseAmount, totalDiscount, totalTax, grandTotal, generatedAt);
    }
}

