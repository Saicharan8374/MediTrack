package main.java.com.airtribe.meditrack.entity;


import main.java.com.airtribe.meditrack.constants.Constants;
import main.java.com.airtribe.meditrack.enums.Specialization;

import java.util.ArrayList;
import java.util.List;

/**
 * Doctor entity extending Person.
 * Demonstrates inheritance, constructor chaining, and method overriding.
 */
public class Doctor extends Person implements Cloneable {

    private static final long serialVersionUID = 2L;

    private Specialization specialization;
    private String licenseNumber;
    private boolean available;
    private List<String> appointmentIds; // shallow copy risk — handled in clone()

    // Static counter for doctors
    private static int doctorCount = 0;

    static {
        System.out.println("[Doctor] Doctor class initialized.");
    }

    /**
     * Full constructor — chains to super().
     */
    public Doctor(String id, String name, int age, String email, String phone,
                  Specialization specialization, String licenseNumber) {
        super(id, name, age, email, phone); // super() call
        this.specialization  = specialization;
        this.licenseNumber   = licenseNumber;
        this.available       = true;
        this.appointmentIds  = new ArrayList<>();
        doctorCount++;
    }

    // Getters & Setters
    public Specialization getSpecialization() { return specialization; }
    public String getLicenseNumber()          { return licenseNumber; }
    public boolean isAvailable()              { return available; }
    public List<String> getAppointmentIds()   { return appointmentIds; }

    public void setSpecialization(Specialization s) { this.specialization = s; }
    public void setAvailable(boolean available)     { this.available = available; }
    public void addAppointmentId(String id)         { this.appointmentIds.add(id); }
    public void removeAppointmentId(String id)      { this.appointmentIds.remove(id); }

    public static int getDoctorCount() { return doctorCount; }

    @Override
    public String getRole() { return "Doctor"; }

    /**
     * Overriding generateBill — Doctor's fee based on specialization.
     */
    @Override
    public double generateBill() {
        double base = specialization.getConsultationFee();
        double taxed = base + (base * Constants.TAX_RATE);
        return Math.round(taxed * 100.0) / 100.0;
    }

    /**
     * Deep clone: new list is created to avoid shared reference.
     */
    @Override
    public Doctor clone() {
        try {
            Doctor cloned = (Doctor) super.clone();
            cloned.appointmentIds = new ArrayList<>(this.appointmentIds); // deep copy of list
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone failed for Doctor", e);
        }
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Specialization: %s | License: %s | Available: %s",
                specialization, licenseNumber, available ? "Yes" : "No");
    }
}

