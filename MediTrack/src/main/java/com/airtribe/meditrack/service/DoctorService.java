package main.java.com.airtribe.meditrack.service;

import main.java.com.airtribe.meditrack.entity.Doctor;
import main.java.com.airtribe.meditrack.enums.Specialization;
import main.java.com.airtribe.meditrack.exception.InvalidDataException;
import main.java.com.airtribe.meditrack.interfaces.Searchable;
import main.java.com.airtribe.meditrack.util.CSVUtil;
import main.java.com.airtribe.meditrack.util.DataStore;
import main.java.com.airtribe.meditrack.util.IdGenerator;
import main.java.com.airtribe.meditrack.util.Validator;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for Doctor CRUD and search operations.
 */
public class DoctorService implements Searchable<Doctor> {

    private final DataStore<Doctor> doctorStore = new DataStore<>("DoctorStore");
    private final IdGenerator idGen = IdGenerator.getInstance();

    // ─── CRUD ─────────────────────────────────────────────────────────────────

    public Doctor addDoctor(String name, int age, String email, String phone,
                            Specialization specialization, String licenseNumber) {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Validator.validateNotEmpty(licenseNumber, "licenseNumber");
        Validator.validateNotNull(specialization, "specialization");

        String id = idGen.generateDoctorId();
        Doctor doctor = new Doctor(id, name, age, email, phone, specialization, licenseNumber);
        doctorStore.save(id, doctor);
        System.out.println("[DoctorService] Registered: " + doctor);
        return doctor;
    }

    public Optional<Doctor> getDoctor(String id) {
        return doctorStore.findById(id);
    }

    public List<Doctor> getAllDoctors() {
        return doctorStore.findAll();
    }

    public List<Doctor> getAvailableDoctors() {
        return doctorStore.findWhere(Doctor::isAvailable);
    }

    public boolean updateDoctor(String id, String name, int age, String email, String phone) {
        Optional<Doctor> opt = doctorStore.findById(id);
        if (opt.isEmpty()) return false;
        Doctor d = opt.get();
        if (name  != null) { Validator.validateName(name);   d.setName(name);   }
        if (email != null) { Validator.validateEmail(email); d.setEmail(email); }
        if (phone != null) { Validator.validatePhone(phone); d.setPhone(phone); }
        if (age   > 0)     { Validator.validateAge(age);     d.setAge(age);     }
        return true;
    }

    public boolean deleteDoctor(String id) {
        boolean removed = doctorStore.delete(id);
        if (removed) System.out.println("[DoctorService] Deleted doctor: " + id);
        return removed;
    }

    public void setAvailability(String id, boolean available) {
        doctorStore.findById(id).ifPresent(d -> d.setAvailable(available));
    }

    // ─── Searchable Implementation ────────────────────────────────────────────

    @Override
    public Doctor searchById(String id) {
        return doctorStore.findById(id)
                .orElseThrow(() -> new InvalidDataException("No doctor found with ID: " + id));
    }

    @Override
    public List<Doctor> searchByName(String name) {
        String lower = name.toLowerCase();
        return doctorStore.findWhere(d -> d.getName().toLowerCase().contains(lower));
    }

    /** Overloaded: search by specialization. */
    public List<Doctor> searchBySpecialization(Specialization spec) {
        return doctorStore.findWhere(d -> d.getSpecialization() == spec);
    }

    /** Overloaded: search by specialization name string. */
    public List<Doctor> searchBySpecialization(String specName) {
        String lower = specName.toLowerCase();
        return doctorStore.findWhere(d ->
                d.getSpecialization().getDisplayName().toLowerCase().contains(lower));
    }

    // ─── Sorted listing (Comparator demo) ────────────────────────────────────

    public List<Doctor> getAllSortedByName() {
        return doctorStore.findAllSorted(Comparator.comparing(Doctor::getName));
    }

    public List<Doctor> getAllSortedBySpecialization() {
        return doctorStore.findAllSorted(
                Comparator.comparing(d -> d.getSpecialization().getDisplayName()));
    }

    // ─── CSV Persistence ─────────────────────────────────────────────────────

    public void loadFromCSV() {
        List<Doctor> loaded = CSVUtil.loadDoctors();
        loaded.forEach(d -> doctorStore.save(d.getId(), d));
    }

    public void saveToCSV() {
        CSVUtil.saveDoctors(doctorStore.findAll());
    }

    public DataStore<Doctor> getStore() { return doctorStore; }
}
