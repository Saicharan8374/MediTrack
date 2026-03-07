package main.java.com.airtribe.meditrack.entity;

import main.java.com.airtribe.meditrack.constants.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Patient entity extending Person.
 * Demonstrates Cloneable with deep copy semantics.
 */
public class Patient extends Person implements Cloneable {

    private static final long serialVersionUID = 3L;

    private String bloodGroup;
    private String medicalHistory;       // simple text for demo
    private List<String> appointmentIds; // list needs deep copy
    private List<String> allergies;
    private boolean hasInsurance;
    private String insuranceId;

    private static int patientCount = 0;

    static {
        System.out.println("[Patient] Patient class initialized.");
    }

    public Patient(String id, String name, int age, String email, String phone,
                   String bloodGroup, String medicalHistory, boolean hasInsurance, String insuranceId) {
        super(id, name, age, email, phone);
        this.bloodGroup     = bloodGroup;
        this.medicalHistory = medicalHistory;
        this.hasInsurance   = hasInsurance;
        this.insuranceId    = insuranceId;
        this.appointmentIds = new ArrayList<>();
        this.allergies      = new ArrayList<>();
        patientCount++;
    }

    // Convenience constructor (no insurance)
    public Patient(String id, String name, int age, String email, String phone, String bloodGroup) {
        this(id, name, age, email, phone, bloodGroup, "None", false, "N/A");
    }

    // Getters & Setters
    public String getBloodGroup()        { return bloodGroup; }
    public String getMedicalHistory()    { return medicalHistory; }
    public List<String> getAppointmentIds() { return appointmentIds; }
    public List<String> getAllergies()   { return allergies; }
    public boolean isHasInsurance()      { return hasInsurance; }
    public String getInsuranceId()       { return insuranceId; }

    public void setBloodGroup(String bg)        { this.bloodGroup = bg; }
    public void setMedicalHistory(String h)     { this.medicalHistory = h; }
    public void setHasInsurance(boolean b)      { this.hasInsurance = b; }
    public void setInsuranceId(String id)       { this.insuranceId = id; }
    public void addAppointmentId(String id)     { this.appointmentIds.add(id); }
    public void removeAppointmentId(String id)  { this.appointmentIds.remove(id); }
    public void addAllergy(String allergy)      { this.allergies.add(allergy); }

    public static int getPatientCount() { return patientCount; }

    @Override
    public String getRole() { return "Patient"; }

    /**
     * Overriding generateBill — flat consultation fee for patients.
     */
    @Override
    public double generateBill() {
        double base = Constants.CONSULTATION_FEE;
        if (hasInsurance) base *= 0.8; // 20% insurance discount
        double taxed = base + (base * Constants.TAX_RATE);
        return Math.round(taxed * 100.0) / 100.0;
    }

    /**
     * Deep clone — both lists are newly allocated.
     */
    @Override
    public Patient clone() {
        try {
            Patient cloned = (Patient) super.clone();
            cloned.appointmentIds = new ArrayList<>(this.appointmentIds); // deep copy
            cloned.allergies      = new ArrayList<>(this.allergies);       // deep copy
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone failed for Patient", e);
        }
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | Blood Group: %s | Insurance: %s | History: %s",
                bloodGroup, hasInsurance ? insuranceId : "None", medicalHistory);
    }
}
