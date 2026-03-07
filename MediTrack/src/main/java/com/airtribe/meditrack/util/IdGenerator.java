package main.java.com.airtribe.meditrack.util;

import main.java.com.airtribe.meditrack.constants.Constants;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Singleton IdGenerator — demonstrates both eager and lazy singleton patterns.
 * Uses AtomicInteger for thread-safe ID generation.
 */
public class IdGenerator {

    // ---- Eager Singleton ----
    private static final IdGenerator INSTANCE = new IdGenerator();

    // AtomicInteger counters — thread-safe
    private final AtomicInteger patientCounter     = new AtomicInteger(1000);
    private final AtomicInteger doctorCounter      = new AtomicInteger(2000);
    private final AtomicInteger appointmentCounter = new AtomicInteger(3000);
    private final AtomicInteger billCounter        = new AtomicInteger(4000);

    private IdGenerator() {
        System.out.println("[IdGenerator] Singleton instance created (eager).");
    }

    /** Returns the single eager instance. */
    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    // ---- Lazy Singleton (inner class holder pattern) ----
    private static class LazyHolder {
        private static final IdGenerator LAZY_INSTANCE = new IdGenerator();
    }

    /** Returns a lazy-initialized instance via holder pattern. */
    public static IdGenerator getLazyInstance() {
        return LazyHolder.LAZY_INSTANCE;
    }

    // ID Generation methods
    public String generatePatientId() {
        return Constants.PATIENT_ID_PREFIX + patientCounter.getAndIncrement();
    }

    public String generateDoctorId() {
        return Constants.DOCTOR_ID_PREFIX + doctorCounter.getAndIncrement();
    }

    public String generateAppointmentId() {
        return Constants.APPOINTMENT_ID_PREFIX + appointmentCounter.getAndIncrement();
    }

    public String generateBillId() {
        return Constants.BILL_ID_PREFIX + billCounter.getAndIncrement();
    }

    /** Seed counters when loading persisted data. */
    public void seedPatientCounter(int value)     { patientCounter.set(Math.max(patientCounter.get(), value)); }
    public void seedDoctorCounter(int value)      { doctorCounter.set(Math.max(doctorCounter.get(), value)); }
    public void seedAppointmentCounter(int value) { appointmentCounter.set(Math.max(appointmentCounter.get(), value)); }
}

