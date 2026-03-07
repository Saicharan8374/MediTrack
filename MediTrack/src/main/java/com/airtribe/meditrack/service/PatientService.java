package main.java.com.airtribe.meditrack.service;

import main.java.com.airtribe.meditrack.entity.Patient;
import main.java.com.airtribe.meditrack.exception.InvalidDataException;
import main.java.com.airtribe.meditrack.interfaces.Searchable;
import main.java.com.airtribe.meditrack.util.CSVUtil;
import main.java.com.airtribe.meditrack.util.DataStore;
import main.java.com.airtribe.meditrack.util.IdGenerator;
import main.java.com.airtribe.meditrack.util.Validator;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for Patient CRUD and search operations.
 * Implements Searchable<Patient> — demonstrates polymorphism overloading.
 */
public class PatientService implements Searchable<Patient> {

    private final DataStore<Patient> patientStore = new DataStore<>("PatientStore");
    private final IdGenerator idGen = IdGenerator.getInstance();

    // ─── CRUD ─────────────────────────────────────────────────────────────────

    /**
     * Register a new patient after validation.
     */
    public Patient addPatient(String name, int age, String email, String phone,
                              String bloodGroup, String medicalHistory,
                              boolean hasInsurance, String insuranceId) {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Validator.validateNotEmpty(bloodGroup, "bloodGroup");

        String id = idGen.generatePatientId();
        Patient patient = new Patient(id, name, age, email, phone,
                bloodGroup, medicalHistory, hasInsurance, insuranceId);
        patientStore.save(id, patient);
        System.out.println("[PatientService] Registered: " + patient);
        return patient;
    }

    /**
     * Overloaded: quick-register with minimal info.
     */
    public Patient addPatient(String name, int age, String email, String phone, String bloodGroup) {
        return addPatient(name, age, email, phone, bloodGroup, "None", false, "N/A");
    }

    public Optional<Patient> getPatient(String id) {
        return patientStore.findById(id);
    }

    public List<Patient> getAllPatients() {
        return patientStore.findAll();
    }

    public boolean updatePatient(String id, String name, int age, String email, String phone) {
        Optional<Patient> opt = patientStore.findById(id);
        if (opt.isEmpty()) return false;
        Patient p = opt.get();
        if (name  != null) { Validator.validateName(name);   p.setName(name);   }
        if (email != null) { Validator.validateEmail(email); p.setEmail(email); }
        if (phone != null) { Validator.validatePhone(phone); p.setPhone(phone); }
        if (age   > 0)     { Validator.validateAge(age);     p.setAge(age);     }
        return true;
    }

    public boolean deletePatient(String id) {
        boolean removed = patientStore.delete(id);
        if (removed) System.out.println("[PatientService] Deleted patient: " + id);
        return removed;
    }

    // ─── Searchable Implementation (Polymorphism — Overloading) ──────────────

    @Override
    public Patient searchById(String id) {
        return patientStore.findById(id)
                .orElseThrow(() -> new InvalidDataException("No patient found with ID: " + id));
    }

    @Override
    public List<Patient> searchByName(String name) {
        String lower = name.toLowerCase();
        return patientStore.findWhere(p -> p.getName().toLowerCase().contains(lower));
    }

    /** Overloaded search by age — demonstrates method overloading. */
    @Override
    public List<Patient> searchByAge(int age) {
        return patientStore.findWhere(p -> p.getAge() == age);
    }

    /** Overloaded: search patients by age range. */
    public List<Patient> searchByAge(int minAge, int maxAge) {
        return patientStore.findWhere(p -> p.getAge() >= minAge && p.getAge() <= maxAge);
    }

    /** Overloaded: search by blood group. */
    public List<Patient> searchByBloodGroup(String bloodGroup) {
        return patientStore.findWhere(p -> p.getBloodGroup().equalsIgnoreCase(bloodGroup));
    }

    // ─── Bulk load (CSV persistence) ─────────────────────────────────────────

    public void loadFromCSV() {
        List<Patient> loaded = CSVUtil.loadPatients();
        loaded.forEach(p -> patientStore.save(p.getId(), p));
    }

    public void saveToCSV() {
        CSVUtil.savePatients(patientStore.findAll());
    }

    /** Expose store for iteration. */
    public DataStore<Patient> getStore() { return patientStore; }
}

