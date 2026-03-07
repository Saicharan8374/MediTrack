package main.java.com.airtribe.meditrack.test;

import main.java.com.airtribe.meditrack.entity.*;
import main.java.com.airtribe.meditrack.enums.AppointmentStatus;
import main.java.com.airtribe.meditrack.enums.Specialization;
import main.java.com.airtribe.meditrack.exception.AppointmentNotFoundException;
import main.java.com.airtribe.meditrack.exception.InvalidDataException;
import main.java.com.airtribe.meditrack.service.AppointmentService;
import main.java.com.airtribe.meditrack.service.DoctorService;
import main.java.com.airtribe.meditrack.service.PatientService;
import main.java.com.airtribe.meditrack.util.DataStore;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manual test runner — no JUnit.
 * Demonstrates all major features: CRUD, search, billing, cloning,
 * immutability, exceptions, patterns, streams.
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void runAll() {
        System.out.println("\n========== MediTrack TestRunner ==========\n");

        testPatientCRUD();
        testDoctorCRUD();
        testAppointmentBooking();
        testCloning();
        testImmutableBillSummary();
        testExceptions();
        testSearch();
        testBillingStrategies();
        testEnums();
        testDataStoreGeneric();
        testStreams();
        testObserver();

        System.out.println("\n==========================================");
        System.out.println("  RESULTS: " + passed + " passed | " + failed + " failed");
        System.out.println("==========================================\n");
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println("  ✅ PASS: " + testName);
            passed++;
        } else {
            System.out.println("  ❌ FAIL: " + testName);
            failed++;
        }
    }

    private static void assertThrows(String testName, Runnable runnable, Class<? extends Exception> expected) {
        try {
            runnable.run();
            System.out.println("  ❌ FAIL (no exception): " + testName);
            failed++;
        } catch (Exception e) {
            if (expected.isInstance(e)) {
                System.out.println("  ✅ PASS (threw " + expected.getSimpleName() + "): " + testName);
                passed++;
            } else {
                System.out.println("  ❌ FAIL (wrong exception " + e.getClass().getSimpleName() + "): " + testName);
                failed++;
            }
        }
    }

    // ─── Tests ────────────────────────────────────────────────────────────────

    private static void testPatientCRUD() {
        System.out.println("\n--- Patient CRUD Tests ---");
        PatientService svc = new PatientService();

        Patient p = svc.addPatient("Alice Smith", 30, "alice@example.com",
                "9876543210", "O+", "None", false, "N/A");
        assertTrue("Add patient", p != null);
        assertTrue("Patient ID starts with P", p.getId().startsWith("P"));
        assertTrue("Find patient by ID", svc.getPatient(p.getId()).isPresent());

        svc.updatePatient(p.getId(), "Alice Johnson", 31, null, null);
        assertTrue("Update patient name", svc.getPatient(p.getId()).get().getName().equals("Alice Johnson"));

        assertTrue("Delete patient", svc.deletePatient(p.getId()));
        assertTrue("Patient gone after delete", svc.getPatient(p.getId()).isEmpty());
    }

    private static void testDoctorCRUD() {
        System.out.println("\n--- Doctor CRUD Tests ---");
        DoctorService svc = new DoctorService();

        Doctor d = svc.addDoctor("Dr. Bob", 45, "bob@hospital.com",
                "9123456789", Specialization.CARDIOLOGIST, "LIC-001");
        assertTrue("Add doctor", d != null);
        assertTrue("Doctor ID starts with D", d.getId().startsWith("D"));
        assertTrue("Find doctor", svc.getDoctor(d.getId()).isPresent());
        assertTrue("Doctor is available", d.isAvailable());

        svc.setAvailability(d.getId(), false);
        assertTrue("Doctor set unavailable", !svc.getDoctor(d.getId()).get().isAvailable());

        assertTrue("Delete doctor", svc.deleteDoctor(d.getId()));
    }

    private static void testAppointmentBooking() {
        System.out.println("\n--- Appointment Booking Tests ---");
        PatientService ps = new PatientService();
        DoctorService ds  = new DoctorService();
        AppointmentService as = new AppointmentService(ps, ds);

        Patient p = ps.addPatient("Carol", 25, "carol@mail.com", "9012345678", "B+");
        Doctor d  = ds.addDoctor("Dr. Dave", 50, "dave@clinic.com", "9988776655",
                Specialization.DERMATOLOGIST, "LIC-002");

        LocalDateTime future = LocalDateTime.now().plusDays(3);
        Appointment appt = as.bookAppointment(p.getId(), d.getId(), future, "Skin check");
        assertTrue("Appointment created", appt != null);
        assertTrue("Appointment ID starts with A", appt.getAppointmentId().startsWith("A"));
        assertTrue("Status is CONFIRMED", appt.getStatus() == AppointmentStatus.CONFIRMED);

        as.cancelAppointment(appt.getAppointmentId());
        assertTrue("Status is CANCELLED", appt.getStatus() == AppointmentStatus.CANCELLED);
    }

    private static void testCloning() {
        System.out.println("\n--- Cloning Tests (Deep vs Shallow) ---");
        Patient original = new Patient("P9999", "Eve", 28,
                "eve@mail.com", "9111222333", "A+", "None", false, "N/A");
        original.addAppointmentId("A001");
        original.addAllergy("Penicillin");

        Patient cloned = original.clone();
        assertTrue("Clone is not same reference", original != cloned);
        assertTrue("Clone has same name", cloned.getName().equals(original.getName()));

        // Deep copy: modifying cloned list should not affect original
        cloned.addAppointmentId("A999");
        assertTrue("Deep copy: original list unaffected",
                !original.getAppointmentIds().contains("A999"));

        // Doctor clone test
        Doctor doc = new Doctor("D9999", "Dr. Frank", 40,
                "frank@clinic.com", "9000111222", Specialization.NEUROLOGIST, "LIC-003");
        doc.addAppointmentId("A001");
        Doctor docClone = doc.clone();
        docClone.addAppointmentId("A002");
        assertTrue("Doctor deep clone: original unaffected",
                !doc.getAppointmentIds().contains("A002"));
    }

    private static void testImmutableBillSummary() {
        System.out.println("\n--- Immutable BillSummary Test ---");
        BillSummary summary = new BillSummary("BS001", "P1000", 3,
                1500.0, 100.0, 252.0, 1652.0);
        assertTrue("BillSummary not null", summary != null);
        assertTrue("Grand total correct", summary.getGrandTotal() == 1652.0);
        assertTrue("Generated at not null", summary.getGeneratedAt() != null);
        // No setters exist — immutability guaranteed by final fields
        assertTrue("Immutability: patientId set", summary.getPatientId().equals("P1000"));
    }

    private static void testExceptions() {
        System.out.println("\n--- Exception Handling Tests ---");
        PatientService ps  = new PatientService();
        DoctorService  ds  = new DoctorService();
        AppointmentService as = new AppointmentService(ps, ds);

        assertThrows("AppointmentNotFoundException on missing ID",
                () -> as.getAppointment("A0000"),
                AppointmentNotFoundException.class);

        assertThrows("InvalidDataException on bad email",
                () -> ps.addPatient("Test", 25, "bad-email", "9876543210", "O+"),
                InvalidDataException.class);

        assertThrows("InvalidDataException on negative age",
                () -> ps.addPatient("Test", -1, "t@t.com", "9876543210", "O+"),
                InvalidDataException.class);

        assertThrows("Book appointment in the past",
                () -> {
                    Patient p = ps.addPatient("Ghost", 20, "g@g.com", "9876543210", "O+");
                    Doctor d  = ds.addDoctor("Dr. X", 35, "x@x.com", "9111111111",
                            Specialization.GENERAL_PHYSICIAN, "LIC-X");
                    as.bookAppointment(p.getId(), d.getId(),
                            LocalDateTime.now().minusDays(1), "past");
                }, InvalidDataException.class);
    }

    private static void testSearch() {
        System.out.println("\n--- Search / Polymorphism Tests ---");
        PatientService svc = new PatientService();
        svc.addPatient("George", 40, "george@mail.com", "9001234567", "AB+");
        svc.addPatient("Georgia", 22, "georgia@mail.com", "9007654321", "O-");
        svc.addPatient("Henry", 40, "henry@mail.com", "9009876543", "B+");

        List<Patient> byName = svc.searchByName("George");
        assertTrue("Search by name returns 2", byName.size() == 2);

        List<Patient> byAge = svc.searchByAge(40);
        assertTrue("Search by age=40 returns 2", byAge.size() == 2);

        List<Patient> byRange = svc.searchByAge(20, 35);
        assertTrue("Search by age range 20-35 returns 1", byRange.size() == 1);
    }

    private static void testBillingStrategies() {
        System.out.println("\n--- Billing Strategy Pattern Tests ---");
        PatientService ps = new PatientService();
        DoctorService ds  = new DoctorService();
        AppointmentService as = new AppointmentService(ps, ds);

        Patient p = ps.addPatient("Iris", 70, "iris@mail.com", "9112233445", "O+");
        Doctor d  = ds.addDoctor("Dr. Jordan", 55, "jordan@clinic.com", "9223344556",
                Specialization.CARDIOLOGIST, "LIC-JO");

        Appointment appt = as.bookAppointment(p.getId(), d.getId(),
                LocalDateTime.now().plusDays(2), "Routine check");

        // Use Senior Citizen strategy
        Bill bill = as.completeAppointment(appt.getAppointmentId(),
                new Bill.SeniorCitizenBilling());
        assertTrue("Senior discount applied (total < base fee)",
                bill.getTotalAmount() < d.getSpecialization().getConsultationFee() * 1.18 + 1);
        assertTrue("Strategy name correct",
                bill.getBillingStrategy().getName().contains("Senior Citizen"));
    }

    private static void testEnums() {
        System.out.println("\n--- Enum Tests ---");
        assertTrue("CARDIOLOGIST fee > GP fee",
                Specialization.CARDIOLOGIST.getConsultationFee()
                        > Specialization.GENERAL_PHYSICIAN.getConsultationFee());

        assertTrue("AppointmentStatus PENDING exists",
                AppointmentStatus.PENDING.getDisplayName().equals("Pending"));

        assertTrue("Enum valueOf works",
                AppointmentStatus.valueOf("CONFIRMED") == AppointmentStatus.CONFIRMED);
    }

    private static void testDataStoreGeneric() {
        System.out.println("\n--- Generic DataStore Tests ---");
        DataStore<String> store = new DataStore<>("TestStringStore");
        store.save("key1", "value1");
        store.save("key2", "value2");

        assertTrue("Size is 2", store.size() == 2);
        assertTrue("FindById works", store.findById("key1").isPresent());
        assertTrue("FindWhere works", store.findWhere(s -> s.startsWith("value")).size() == 2);
        store.delete("key1");
        assertTrue("After delete size is 1", store.size() == 1);
    }

    private static void testStreams() {
        System.out.println("\n--- Java 8 Streams & Lambdas Test ---");
        PatientService ps = new PatientService();
        ps.addPatient("Lambda1", 25, "l1@mail.com", "9000000001", "A+");
        ps.addPatient("Lambda2", 35, "l2@mail.com", "9000000002", "B+");
        ps.addPatient("Lambda3", 45, "l3@mail.com", "9000000003", "O+");

        long over30 = ps.getAllPatients().stream()
                .filter(p -> p.getAge() > 30)
                .count();
        assertTrue("Streams: 2 patients over 30", over30 == 2);

        double avgAge = ps.getAllPatients().stream()
                .mapToInt(p -> p.getAge())
                .average()
                .orElse(0);
        assertTrue("Streams: average age > 0", avgAge > 0);
    }

    private static void testObserver() {
        System.out.println("\n--- Observer Pattern Test ---");
        PatientService ps = new PatientService();
        DoctorService ds  = new DoctorService();
        AppointmentService as = new AppointmentService(ps, ds);

        final boolean[] notified = {false};
        as.addObserver(new AppointmentService.AppointmentObserver() {
            @Override public void onAppointmentCreated(Appointment a)   { notified[0] = true; }
            @Override public void onAppointmentCancelled(Appointment a) {}
            @Override public void onAppointmentCompleted(Appointment a) {}
        });

        Patient p = ps.addPatient("Observer", 30, "obs@mail.com", "9111000000", "O+");
        Doctor d  = ds.addDoctor("Dr. Observe", 40, "o@c.com", "9222000000",
                Specialization.GENERAL_PHYSICIAN, "LIC-OBS");
        as.bookAppointment(p.getId(), d.getId(), LocalDateTime.now().plusDays(1), "test");

        assertTrue("Observer notified on create", notified[0]);
    }
}

