package main.java.com.airtribe.meditrack.enums;

/**
 * Doctor specializations available in the clinic.
 */
public enum Specialization {
    GENERAL_PHYSICIAN("General Physician", 500.0),
    CARDIOLOGIST("Cardiologist", 1200.0),
    DERMATOLOGIST("Dermatologist", 800.0),
    NEUROLOGIST("Neurologist", 1500.0),
    ORTHOPEDIC("Orthopedic", 1000.0),
    PEDIATRICIAN("Pediatrician", 700.0),
    PSYCHIATRIST("Psychiatrist", 1100.0),
    GYNECOLOGIST("Gynecologist", 900.0),
    ENT_SPECIALIST("ENT Specialist", 850.0),
    OPHTHALMOLOGIST("Ophthalmologist", 950.0);

    private final String displayName;
    private final double consultationFee;

    Specialization(String displayName, double consultationFee) {
        this.displayName = displayName;
        this.consultationFee = consultationFee;
    }

    public String getDisplayName() { return displayName; }
    public double getConsultationFee() { return consultationFee; }

    @Override
    public String toString() { return displayName; }
}