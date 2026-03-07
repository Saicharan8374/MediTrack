package main.java.com.airtribe.meditrack.entity;

import main.java.com.airtribe.meditrack.enums.AppointmentStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Appointment entity linking a Patient and a Doctor.
 * Demonstrates Cloneable with deep copy for nested objects.
 */
public class Appointment implements Serializable, Cloneable {

    private static final long serialVersionUID = 4L;

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime appointmentDateTime;
    private AppointmentStatus status;
    private String notes;
    private double billAmount;

    public Appointment(String appointmentId, String patientId, String doctorId,
                       LocalDateTime appointmentDateTime, String notes) {
        this.appointmentId       = appointmentId;
        this.patientId           = patientId;
        this.doctorId            = doctorId;
        this.appointmentDateTime = appointmentDateTime;
        this.status              = AppointmentStatus.PENDING;
        this.notes               = notes;
        this.billAmount          = 0.0;
    }

    // Getters
    public String getAppointmentId()              { return appointmentId; }
    public String getPatientId()                  { return patientId; }
    public String getDoctorId()                   { return doctorId; }
    public LocalDateTime getAppointmentDateTime() { return appointmentDateTime; }
    public AppointmentStatus getStatus()          { return status; }
    public String getNotes()                      { return notes; }
    public double getBillAmount()                 { return billAmount; }

    // Setters
    public void setStatus(AppointmentStatus status)             { this.status = status; }
    public void setNotes(String notes)                          { this.notes = notes; }
    public void setBillAmount(double billAmount)                { this.billAmount = billAmount; }
    public void setAppointmentDateTime(LocalDateTime dateTime)  { this.appointmentDateTime = dateTime; }

    /**
     * Deep clone — LocalDateTime is effectively immutable; status/enum is fine.
     * For this demo, appointmentDateTime re-assignment equals deep copy.
     */
    @Override
    public Appointment clone() {
        try {
            Appointment cloned = (Appointment) super.clone();
            // LocalDateTime is immutable — no explicit deep copy needed
            // status is an enum — safe to share
            cloned.appointmentDateTime = LocalDateTime.of(
                    appointmentDateTime.toLocalDate(),
                    appointmentDateTime.toLocalTime()
            );
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone failed for Appointment", e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        Appointment a = (Appointment) o;
        return appointmentId != null && appointmentId.equals(a.appointmentId);
    }

    @Override
    public int hashCode() {
        return appointmentId != null ? appointmentId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format(
                "Appointment[%s] Patient: %s | Doctor: %s | DateTime: %s | Status: %s | Bill: %.2f | Notes: %s",
                appointmentId, patientId, doctorId, appointmentDateTime, status, billAmount, notes);
    }
}

