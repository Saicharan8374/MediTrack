package main.java.com.airtribe.meditrack.service;

import main.java.com.airtribe.meditrack.entity.*;
import main.java.com.airtribe.meditrack.enums.AppointmentStatus;
import main.java.com.airtribe.meditrack.exception.AppointmentNotFoundException;
import main.java.com.airtribe.meditrack.exception.InvalidDataException;
import main.java.com.airtribe.meditrack.util.CSVUtil;
import main.java.com.airtribe.meditrack.util.DataStore;
import main.java.com.airtribe.meditrack.util.DateUtil;
import main.java.com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AppointmentService — manages appointment lifecycle.
 * Implements Observer pattern for appointment notifications.
 */
public class AppointmentService {

    // ─── Observer Pattern ─────────────────────────────────────────────────────

    /** Observer interface for appointment events. */
    public interface AppointmentObserver {
        void onAppointmentCreated(Appointment appointment);
        void onAppointmentCancelled(Appointment appointment);
        void onAppointmentCompleted(Appointment appointment);
    }

    /** Console-based observer implementation. */
    public static class ConsoleNotifier implements AppointmentObserver {
        @Override
        public void onAppointmentCreated(Appointment a) {
            System.out.println("  🔔 NOTIFICATION: Appointment " + a.getAppointmentId()
                    + " created for " + a.getPatientId() + " with Dr. " + a.getDoctorId()
                    + " at " + a.getAppointmentDateTime());
        }
        @Override
        public void onAppointmentCancelled(Appointment a) {
            System.out.println("  🔔 NOTIFICATION: Appointment " + a.getAppointmentId()
                    + " has been CANCELLED.");
        }
        @Override
        public void onAppointmentCompleted(Appointment a) {
            System.out.println("  🔔 NOTIFICATION: Appointment " + a.getAppointmentId()
                    + " marked COMPLETED. Bill: ₹" + a.getBillAmount());
        }
    }

    private final List<AppointmentObserver> observers = new ArrayList<>();

    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    private void notifyCreated(Appointment a)   { observers.forEach(o -> o.onAppointmentCreated(a)); }
    private void notifyCancelled(Appointment a) { observers.forEach(o -> o.onAppointmentCancelled(a)); }
    private void notifyCompleted(Appointment a) { observers.forEach(o -> o.onAppointmentCompleted(a)); }

    // ─── Core ─────────────────────────────────────────────────────────────────

    private final DataStore<Appointment> appointmentStore = new DataStore<>("AppointmentStore");
    private final DataStore<Bill> billStore = new DataStore<>("BillStore");
    private final IdGenerator idGen = IdGenerator.getInstance();
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentService(PatientService patientService, DoctorService doctorService) {
        this.patientService = patientService;
        this.doctorService  = doctorService;
        addObserver(new ConsoleNotifier());
    }

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public Appointment bookAppointment(String patientId, String doctorId,
                                       LocalDateTime dateTime, String notes) {
        // Validate patient
        Patient patient = patientService.getPatient(patientId)
                .orElseThrow(() -> new InvalidDataException("Patient not found: " + patientId));

        // Validate doctor
        Doctor doctor = doctorService.getDoctor(doctorId)
                .orElseThrow(() -> new InvalidDataException("Doctor not found: " + doctorId));

        if (!doctor.isAvailable()) {
            throw new InvalidDataException("Doctor " + doctorId + " is not available.");
        }

        // Check date is in the future
        if (DateUtil.isPastDateTime(dateTime)) {
            throw new InvalidDataException("dateTime", dateTime,
                    "Appointment date must be in the future.");
        }

        // Check for scheduling conflicts
        boolean conflict = appointmentStore.findWhere(a ->
                a.getDoctorId().equals(doctorId)
                        && a.getAppointmentDateTime().equals(dateTime)
                        && a.getStatus() != AppointmentStatus.CANCELLED).size() > 0;

        if (conflict) {
            throw new InvalidDataException("Doctor already has an appointment at this time slot.");
        }

        String id = idGen.generateAppointmentId();
        Appointment appointment = new Appointment(id, patientId, doctorId, dateTime,
                notes == null ? "" : notes);
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        appointmentStore.save(id, appointment);
        patient.addAppointmentId(id);
        doctor.addAppointmentId(id);

        notifyCreated(appointment);
        return appointment;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Appointment getAppointment(String id) {
        return appointmentStore.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    public List<Appointment> getAllAppointments() {
        return appointmentStore.findAll();
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentStore.findWhere(a -> a.getPatientId().equals(patientId));
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointmentStore.findWhere(a -> a.getDoctorId().equals(doctorId));
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentStore.findWhere(a -> a.getStatus() == status);
    }

    // ─── CANCEL ───────────────────────────────────────────────────────────────

    public void cancelAppointment(String id) {
        Appointment appt = getAppointment(id);
        if (appt.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Appointment already cancelled: " + id);
        }
        appt.setStatus(AppointmentStatus.CANCELLED);

        // Free up doctor
        doctorService.getDoctor(appt.getDoctorId())
                .ifPresent(d -> d.removeAppointmentId(id));

        notifyCancelled(appt);
    }

    // ─── COMPLETE & BILLING ───────────────────────────────────────────────────

    public Bill completeAppointment(String id, Bill.BillingStrategy strategy) {
        Appointment appt = getAppointment(id);
        if (appt.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidDataException("Only confirmed appointments can be completed.");
        }

        Doctor doctor = doctorService.getDoctor(appt.getDoctorId())
                .orElseThrow(() -> new InvalidDataException("Doctor not found."));

        double base = doctor.getSpecialization().getConsultationFee();

        // Factory: create Bill using the strategy
        String billId = idGen.generateBillId();
        Bill bill = new Bill(billId, id, appt.getPatientId(), base, strategy);

        appt.setStatus(AppointmentStatus.COMPLETED);
        appt.setBillAmount(bill.getTotalAmount());
        billStore.save(billId, bill);

        notifyCompleted(appt);
        return bill;
    }

    /** Overloaded: complete with default billing strategy. */
    public Bill completeAppointment(String id) {
        return completeAppointment(id, new Bill.StandardBilling());
    }

    // ─── Bill Summary ─────────────────────────────────────────────────────────

    public BillSummary getPatientBillSummary(String patientId) {
        List<Appointment> patientAppts = getAppointmentsByPatient(patientId);
        List<Bill> patientBills = billStore.findWhere(b -> b.getPatientId().equals(patientId));

        double totalBase     = patientBills.stream().mapToDouble(Bill::getBaseAmount).sum();
        double totalDiscount = patientBills.stream().mapToDouble(Bill::getDiscount).sum();
        double totalTax      = patientBills.stream().mapToDouble(Bill::getTaxAmount).sum();
        double grandTotal    = patientBills.stream().mapToDouble(Bill::getTotalAmount).sum();

        return new BillSummary(
                "BS-" + patientId,
                patientId,
                patientAppts.size(),
                totalBase, totalDiscount, totalTax, grandTotal);
    }

    // ─── CSV Persistence ─────────────────────────────────────────────────────

    public void loadFromCSV() {
        List<Appointment> loaded = CSVUtil.loadAppointments();
        loaded.forEach(a -> appointmentStore.save(a.getAppointmentId(), a));
    }

    public void saveToCSV() {
        CSVUtil.saveAppointments(appointmentStore.findAll());
    }

    public DataStore<Bill> getBillStore() { return billStore; }
    public DataStore<Appointment> getAppointmentStore() { return appointmentStore; }
}

