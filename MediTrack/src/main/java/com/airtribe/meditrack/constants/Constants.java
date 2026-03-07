package main.java.com.airtribe.meditrack.constants;


/**
 * Application-wide constants for MediTrack.
 */
public final class Constants {

    private Constants() {} // prevent instantiation

    // Tax & Billing
    public static final double TAX_RATE = 0.18; // 18% GST
    public static final double CONSULTATION_FEE = 500.0;
    public static final double SPECIALIST_FEE   = 1000.0;

    // File paths
    public static final String DATA_DIR              = "data/";
    public static final String PATIENTS_CSV          = DATA_DIR + "patients.csv";
    public static final String DOCTORS_CSV           = DATA_DIR + "doctors.csv";
    public static final String APPOINTMENTS_CSV      = DATA_DIR + "appointments.csv";
    public static final String SERIALIZED_DATA_FILE  = DATA_DIR + "meditrack.ser";

    // ID prefixes
    public static final String PATIENT_ID_PREFIX     = "P";
    public static final String DOCTOR_ID_PREFIX      = "D";
    public static final String APPOINTMENT_ID_PREFIX = "A";
    public static final String BILL_ID_PREFIX        = "B";

    // Date format
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm";

    // Static initializer block - logs startup config
    static {
        System.out.println("[Constants] Loaded: TAX_RATE=" + TAX_RATE
                + ", CONSULTATION_FEE=" + CONSULTATION_FEE
                + ", SPECIALIST_FEE=" + SPECIALIST_FEE);
    }
}
