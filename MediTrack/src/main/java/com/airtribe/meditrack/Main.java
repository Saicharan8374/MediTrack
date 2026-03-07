package main.java.com.airtribe.meditrack;

import main.java.com.airtribe.meditrack.entity.Doctor;
import main.java.com.airtribe.meditrack.enums.Specialization;
import main.java.com.airtribe.meditrack.test.TestRunner;
import main.java.com.airtribe.meditrack.entity.*;
import main.java.com.airtribe.meditrack.enums.AppointmentStatus;
import main.java.com.airtribe.meditrack.service.AppointmentService;
import main.java.com.airtribe.meditrack.service.DoctorService;
import main.java.com.airtribe.meditrack.service.PatientService;
import main.java.com.airtribe.meditrack.util.AIHelper;
import main.java.com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;
import java.util.*;

/**
 * MediTrack entry point.
 * Menu-driven console UI. Supports --loadData and --runTests flags.
 */
public class Main {

    private static final PatientService     patientService     = new PatientService();
    private static final DoctorService      doctorService      = new DoctorService();
    private static final AppointmentService appointmentService =
            new AppointmentService(patientService, doctorService);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       MediTrack — Clinic Manager      ║");
        System.out.println("╚══════════════════════════════════════╝");

        // Command-line argument handling
        boolean loadData  = false;
        boolean runTests  = false;
        for (String arg : args) {
            if ("--loadData".equalsIgnoreCase(arg)) loadData = true;
            if ("--runTests".equalsIgnoreCase(arg)) runTests = true;
        }

        if (loadData) {
            System.out.println("[Main] Loading persisted data from CSV...");
            patientService.loadFromCSV();
            doctorService.loadFromCSV();
            appointmentService.loadFromCSV();
        } else {
            seedSampleData();
        }

        if (runTests) {
            TestRunner.runAll();
            return;
        }

        mainMenu();
    }

    // ─── MAIN MENU ────────────────────────────────────────────────────────────

    private static void mainMenu() {
        while (true) {
            System.out.println("\n══════════════ MAIN MENU ══════════════");
            System.out.println("  1. Patient Management");
            System.out.println("  2. Doctor Management");
            System.out.println("  3. Appointment Management");
            System.out.println("  4. Billing");
            System.out.println("  5. Search");
            System.out.println("  6. Reports & Summaries");
            System.out.println("  7. Save Data to CSV");
            System.out.println("  8. Run Tests");
            System.out.println("  0. Exit");
            System.out.print("  Choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": patientMenu();     break;
                case "2": doctorMenu();      break;
                case "3": appointmentMenu(); break;
                case "4": billingMenu();     break;
                case "5": searchMenu();      break;
                case "6": reportsMenu();     break;
                case "7": saveData();        break;
                case "8": TestRunner.runAll(); break;
                case "0": {
                    System.out.println("Goodbye! Saving data...");
                    saveData();
                    return;
                }
                default: System.out.println("Invalid option.");
            }
        }
    }

    // ─── PATIENT MENU ─────────────────────────────────────────────────────────

    private static void patientMenu() {
        while (true) {
            System.out.println("\n--- Patient Management ---");
            System.out.println("  1. Add Patient");
            System.out.println("  2. View All Patients");
            System.out.println("  3. View Patient by ID");
            System.out.println("  4. Update Patient");
            System.out.println("  5. Delete Patient");
            System.out.println("  6. View Patient Appointments");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1": addPatient();                break;
                case "2": listAll(patientService.getAllPatients(), "Patients"); break;
                case "3": viewPatient();               break;
                case "4": updatePatient();             break;
                case "5": deletePatient();             break;
                case "6": viewPatientAppointments();   break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void addPatient() {
        try {
            System.out.print("  Name: "); String name = scanner.nextLine().trim();
            System.out.print("  Age: ");  int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("  Email: "); String email = scanner.nextLine().trim();
            System.out.print("  Phone (10-digit): "); String phone = scanner.nextLine().trim();
            System.out.print("  Blood Group (e.g. O+): "); String bg = scanner.nextLine().trim();
            System.out.print("  Medical History: "); String history = scanner.nextLine().trim();
            System.out.print("  Has Insurance? (y/n): "); boolean ins = scanner.nextLine().trim().equalsIgnoreCase("y");
            String insId = "N/A";
            if (ins) { System.out.print("  Insurance ID: "); insId = scanner.nextLine().trim(); }

            Patient p = patientService.addPatient(name, age, email, phone, bg, history, ins, insId);
            System.out.println("  ✅ Patient registered: " + p.getId());
        } catch (Exception e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }
    }

    private static void viewPatient() {
        System.out.print("  Patient ID: ");
        String id = scanner.nextLine().trim();
        patientService.getPatient(id).ifPresentOrElse(
                p -> System.out.println("  " + p),
                () -> System.out.println("  Not found: " + id));
    }

    private static void updatePatient() {
        System.out.print("  Patient ID: "); String id = scanner.nextLine().trim();
        if (patientService.getPatient(id).isEmpty()) { System.out.println("  Not found."); return; }
        System.out.print("  New Name (blank=skip): "); String name = blankToNull(scanner.nextLine());
        System.out.print("  New Age (0=skip): ");      int age = intOrZero(scanner.nextLine());
        System.out.print("  New Email (blank=skip): "); String email = blankToNull(scanner.nextLine());
        System.out.print("  New Phone (blank=skip): "); String phone = blankToNull(scanner.nextLine());
        try {
            patientService.updatePatient(id, name, age, email, phone);
            System.out.println("  ✅ Updated.");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private static void deletePatient() {
        System.out.print("  Patient ID: ");
        boolean ok = patientService.deletePatient(scanner.nextLine().trim());
        System.out.println(ok ? "  ✅ Deleted." : "  Not found.");
    }

    private static void viewPatientAppointments() {
        System.out.print("  Patient ID: "); String id = scanner.nextLine().trim();
        listAll(appointmentService.getAppointmentsByPatient(id), "Appointments for " + id);
    }

    // ─── DOCTOR MENU ──────────────────────────────────────────────────────────

    private static void doctorMenu() {
        while (true) {
            System.out.println("\n--- Doctor Management ---");
            System.out.println("  1. Add Doctor");
            System.out.println("  2. View All Doctors");
            System.out.println("  3. View Doctor by ID");
            System.out.println("  4. View Available Doctors");
            System.out.println("  5. Update Doctor");
            System.out.println("  6. Toggle Availability");
            System.out.println("  7. Delete Doctor");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1": addDoctor(); break;
                case "2": listAll(doctorService.getAllDoctors(), "All Doctors"); break;
                case "3": viewDoctor(); break;
                case "4": listAll(doctorService.getAvailableDoctors(), "Available Doctors"); break;
                case "5": updateDoctor(); break;
                case "6": toggleAvailability(); break;
                case "7": deleteDoctor(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void addDoctor() {
        try {
            System.out.print("  Name: "); String name = scanner.nextLine().trim();
            System.out.print("  Age: ");  int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("  Email: "); String email = scanner.nextLine().trim();
            System.out.print("  Phone: "); String phone = scanner.nextLine().trim();
            System.out.println("  Specializations:");
            Specialization[] specs = Specialization.values();
            for (int i = 0; i < specs.length; i++) {
                System.out.printf("    %2d. %s%n", i + 1, specs[i].getDisplayName());
            }
            System.out.print("  Choose (1-" + specs.length + "): ");
            int si = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (si < 0 || si >= specs.length) throw new IllegalArgumentException("Invalid specialization");
            Specialization spec = specs[si];
            System.out.print("  License Number: "); String lic = scanner.nextLine().trim();

            Doctor d = doctorService.addDoctor(name, age, email, phone, spec, lic);
            System.out.println("  ✅ Doctor registered: " + d.getId());
        } catch (Exception e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }
    }

    private static void viewDoctor() {
        System.out.print("  Doctor ID: ");
        doctorService.getDoctor(scanner.nextLine().trim()).ifPresentOrElse(
                d -> System.out.println("  " + d),
                () -> System.out.println("  Not found."));
    }

    private static void updateDoctor() {
        System.out.print("  Doctor ID: "); String id = scanner.nextLine().trim();
        if (doctorService.getDoctor(id).isEmpty()) { System.out.println("  Not found."); return; }
        System.out.print("  New Name (blank=skip): "); String name = blankToNull(scanner.nextLine());
        System.out.print("  New Age (0=skip): ");      int age = intOrZero(scanner.nextLine());
        System.out.print("  New Email (blank=skip): "); String email = blankToNull(scanner.nextLine());
        System.out.print("  New Phone (blank=skip): "); String phone = blankToNull(scanner.nextLine());
        try {
            doctorService.updateDoctor(id, name, age, email, phone);
            System.out.println("  ✅ Updated.");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private static void toggleAvailability() {
        System.out.print("  Doctor ID: "); String id = scanner.nextLine().trim();
        doctorService.getDoctor(id).ifPresentOrElse(d -> {
            doctorService.setAvailability(id, !d.isAvailable());
            System.out.println("  ✅ Availability set to: " + !d.isAvailable());
        }, () -> System.out.println("  Not found."));
    }

    private static void deleteDoctor() {
        System.out.print("  Doctor ID: ");
        boolean ok = doctorService.deleteDoctor(scanner.nextLine().trim());
        System.out.println(ok ? "  ✅ Deleted." : "  Not found.");
    }

    // ─── APPOINTMENT MENU ─────────────────────────────────────────────────────

    private static void appointmentMenu() {
        while (true) {
            System.out.println("\n--- Appointment Management ---");
            System.out.println("  1. Book Appointment");
            System.out.println("  2. View All Appointments");
            System.out.println("  3. View Appointment by ID");
            System.out.println("  4. View by Status");
            System.out.println("  5. Cancel Appointment");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1": bookAppointment();  break;
                case "2": listAll(appointmentService.getAllAppointments(), "All Appointments"); break;
                case "3": viewAppointment();  break;
                case "4": viewByStatus();     break;
                case "5": cancelAppointment(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void bookAppointment() {
        try {
            System.out.print("  Patient ID: "); String pid = scanner.nextLine().trim();
            System.out.print("  Doctor ID: ");  String did = scanner.nextLine().trim();
            System.out.print("  Date-Time (yyyy-MM-dd HH:mm): ");
            LocalDateTime dt = DateUtil.parseDateTime(scanner.nextLine().trim());
            System.out.print("  Notes: "); String notes = scanner.nextLine().trim();

            Appointment a = appointmentService.bookAppointment(pid, did, dt, notes);
            System.out.println("  ✅ Booked: " + a.getAppointmentId());
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private static void viewAppointment() {
        System.out.print("  Appointment ID: "); String id = scanner.nextLine().trim();
        try {
            System.out.println("  " + appointmentService.getAppointment(id));
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private static void viewByStatus() {
        System.out.println("  Status (PENDING/CONFIRMED/CANCELLED/COMPLETED): ");
        try {
            AppointmentStatus status = AppointmentStatus.valueOf(scanner.nextLine().trim().toUpperCase());
            listAll(appointmentService.getAppointmentsByStatus(status), "Appointments - " + status);
        } catch (Exception e) {
            System.out.println("  ❌ Invalid status.");
        }
    }

    private static void cancelAppointment() {
        System.out.print("  Appointment ID: ");
        try {
            appointmentService.cancelAppointment(scanner.nextLine().trim());
            System.out.println("  ✅ Cancelled.");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    // ─── BILLING MENU ─────────────────────────────────────────────────────────

    private static void billingMenu() {
        while (true) {
            System.out.println("\n--- Billing ---");
            System.out.println("  1. Complete Appointment & Generate Bill");
            System.out.println("  2. View Patient Bill Summary");
            System.out.println("  0. Back");
            System.out.print("  Choice: ");

            switch (scanner.nextLine().trim()) {
                case "1": completeBilling(); break;
                case "2": patientBillSummary(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void completeBilling() {
        try {
            System.out.print("  Appointment ID: "); String id = scanner.nextLine().trim();
            System.out.println("  Billing Strategy:");
            System.out.println("    1. Standard");
            System.out.println("    2. Insurance (20% off)");
            System.out.println("    3. Senior Citizen (15% off)");
            System.out.print("  Choice: ");

            Bill.BillingStrategy strategy;
            switch (scanner.nextLine().trim()) {
                case "2": strategy = new Bill.InsuranceBilling(0.20); break;
                case "3": strategy = new Bill.SeniorCitizenBilling();  break;
                default:  strategy = new Bill.StandardBilling();       break;
            }

            Bill bill = appointmentService.completeAppointment(id, strategy);
            System.out.println("  ✅ " + bill);
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private static void patientBillSummary() {
        System.out.print("  Patient ID: ");
        try {
            BillSummary summary = appointmentService.getPatientBillSummary(scanner.nextLine().trim());
            System.out.println(summary);
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    // ─── SEARCH MENU ──────────────────────────────────────────────────────────

    private static void searchMenu() {
        System.out.println("\n--- Search ---");
        System.out.println("  1. Search Patient by Name");
        System.out.println("  2. Search Patient by Age");
        System.out.println("  3. Search Patient by Blood Group");
        System.out.println("  4. Search Doctor by Name");
        System.out.println("  5. Search Doctor by Specialization");
        System.out.println("  6. AI Symptom → Specialization Suggestion");
        System.out.print("  Choice: ");

        switch (scanner.nextLine().trim()) {
            case "1": { System.out.print("  Name: ");
                listAll(patientService.searchByName(scanner.nextLine().trim()), "Results"); break; }
            case "2": { System.out.print("  Age: ");
                listAll(patientService.searchByAge(intOrZero(scanner.nextLine())), "Results"); break; }
            case "3": { System.out.print("  Blood Group: ");
                listAll(patientService.searchByBloodGroup(scanner.nextLine().trim()), "Results"); break; }
            case "4": { System.out.print("  Name: ");
                listAll(doctorService.searchByName(scanner.nextLine().trim()), "Results"); break; }
            case "5": { System.out.print("  Specialization keyword: ");
                listAll(doctorService.searchBySpecialization(scanner.nextLine().trim()), "Results"); break; }
            case "6": {
                System.out.print("  Describe symptoms: ");
                String symptoms = scanner.nextLine().trim();
                Specialization suggested = AIHelper.suggestSpecialization(symptoms);
                System.out.println("  🤖 Suggested: " + suggested.getDisplayName()
                        + " (Fee: ₹" + suggested.getConsultationFee() + ")");
                List<Doctor> docs = AIHelper.suggestDoctors(doctorService.getAllDoctors(), suggested);
                listAll(docs, "Available Doctors");
                break;
            }
            default: System.out.println("Invalid option.");
        }
    }

    // ─── REPORTS MENU ─────────────────────────────────────────────────────────

    private static void reportsMenu() {
        System.out.println("\n--- Reports ---");
        System.out.println("  Total Patients  : " + patientService.getAllPatients().size());
        System.out.println("  Total Doctors   : " + doctorService.getAllDoctors().size());
        System.out.println("  Total Appts     : " + appointmentService.getAllAppointments().size());

        long confirmed = appointmentService.getAppointmentsByStatus(AppointmentStatus.CONFIRMED).size();
        long cancelled = appointmentService.getAppointmentsByStatus(AppointmentStatus.CANCELLED).size();
        long completed = appointmentService.getAppointmentsByStatus(AppointmentStatus.COMPLETED).size();

        System.out.println("  Confirmed Appts : " + confirmed);
        System.out.println("  Cancelled Appts : " + cancelled);
        System.out.println("  Completed Appts : " + completed);

        // Streams: average doctor fee
        double avgFee = doctorService.getAllDoctors().stream()
                .mapToDouble(d -> d.getSpecialization().getConsultationFee())
                .average()
                .orElse(0);
        System.out.printf("  Avg Consult Fee : ₹%.2f%n", avgFee);

        // Doctors sorted by name
        System.out.println("\n  Doctors (sorted by name):");
        doctorService.getAllSortedByName().forEach(d ->
                System.out.println("    " + d.getId() + " - " + d.getName()
                        + " [" + d.getSpecialization() + "]"));
    }

    // ─── Save / Seed ──────────────────────────────────────────────────────────

    private static void saveData() {
        patientService.saveToCSV();
        doctorService.saveToCSV();
        appointmentService.saveToCSV();
        System.out.println("[Main] Data saved to CSV files in data/");
    }

    private static void seedSampleData() {
        System.out.println("[Main] Seeding sample data...");
        try {
            patientService.addPatient("Ravi Kumar",    35, "ravi@email.com",    "9876543210", "O+",  "Hypertension", true, "INS-001");
            patientService.addPatient("Priya Reddy",   28, "priya@email.com",   "9123456789", "B+",  "None", false, "N/A");
            patientService.addPatient("Suresh Babu",   55, "suresh@email.com",  "9988776655", "AB+", "Diabetes", true, "INS-002");
            patientService.addPatient("Anjali Singh",  22, "anjali@email.com",  "9001122334", "A-",  "None", false, "N/A");

            doctorService.addDoctor("Dr. Anil Sharma",  45, "anil@clinic.com",   "9111222333", Specialization.CARDIOLOGIST,      "LIC-C001");
            doctorService.addDoctor("Dr. Meena Rao",    40, "meena@clinic.com",  "9222333444", Specialization.DERMATOLOGIST,     "LIC-D001");
            doctorService.addDoctor("Dr. Rajan Nair",   50, "rajan@clinic.com",  "9333444555", Specialization.GENERAL_PHYSICIAN, "LIC-G001");
            doctorService.addDoctor("Dr. Sunita Joshi", 38, "sunita@clinic.com", "9444555666", Specialization.NEUROLOGIST,       "LIC-N001");

            System.out.println("[Main] Sample data seeded successfully.");
        } catch (Exception e) {
            System.err.println("[Main] Error seeding data: " + e.getMessage());
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private static <T> void listAll(List<T> items, String title) {
        System.out.println("\n  === " + title + " (" + items.size() + " records) ===");
        if (items.isEmpty()) { System.out.println("  (none)"); return; }
        items.forEach(item -> System.out.println("  " + item));
    }

    private static String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private static int intOrZero(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
}
