package main.java.com.airtribe.meditrack.util;
import main.java.com.airtribe.meditrack.constants.Constants;
import main.java.com.airtribe.meditrack.entity.Appointment;
import main.java.com.airtribe.meditrack.entity.Patient;
import main.java.com.airtribe.meditrack.entity.Doctor;
import main.java.com.airtribe.meditrack.enums.AppointmentStatus;
import main.java.com.airtribe.meditrack.enums.Specialization;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CSVUtil handles save/load of entities to/from CSV files.
 * Uses try-with-resources. Parses with String.split(",").
 */
public class CSVUtil {

    private CSVUtil() {}

    // ─── PATIENTS ─────────────────────────────────────────────────────────────

    public static void savePatients(List<Patient> patients) {
        createDataDir();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(Constants.PATIENTS_CSV))) {
            bw.write("id,name,age,email,phone,bloodGroup,medicalHistory,hasInsurance,insuranceId");
            bw.newLine();
            for (Patient p : patients) {
                bw.write(String.join(",",
                        escape(p.getId()),
                        escape(p.getName()),
                        String.valueOf(p.getAge()),
                        escape(p.getEmail()),
                        escape(p.getPhone()),
                        escape(p.getBloodGroup()),
                        escape(p.getMedicalHistory()),
                        String.valueOf(p.isHasInsurance()),
                        escape(p.getInsuranceId())));
                bw.newLine();
            }
            System.out.println("[CSVUtil] Saved " + patients.size() + " patients to " + Constants.PATIENTS_CSV);
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error saving patients: " + e.getMessage());
        }
    }

    public static List<Patient> loadPatients() {
        List<Patient> list = new ArrayList<>();
        File file = new File(Constants.PATIENTS_CSV);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                String[] parts = line.split(",", -1);
                if (parts.length < 9) continue;
                Patient p = new Patient(
                        parts[0].trim(), parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        parts[3].trim(), parts[4].trim(),
                        parts[5].trim(), parts[6].trim(),
                        Boolean.parseBoolean(parts[7].trim()), parts[8].trim());
                list.add(p);
            }
            System.out.println("[CSVUtil] Loaded " + list.size() + " patients.");
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error loading patients: " + e.getMessage());
        }
        return list;
    }

    // ─── DOCTORS ──────────────────────────────────────────────────────────────

    public static void saveDoctors(List<Doctor> doctors) {
        createDataDir();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(Constants.DOCTORS_CSV))) {
            bw.write("id,name,age,email,phone,specialization,licenseNumber,available");
            bw.newLine();
            for (Doctor d : doctors) {
                bw.write(String.join(",",
                        escape(d.getId()),
                        escape(d.getName()),
                        String.valueOf(d.getAge()),
                        escape(d.getEmail()),
                        escape(d.getPhone()),
                        d.getSpecialization().name(),
                        escape(d.getLicenseNumber()),
                        String.valueOf(d.isAvailable())));
                bw.newLine();
            }
            System.out.println("[CSVUtil] Saved " + doctors.size() + " doctors.");
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error saving doctors: " + e.getMessage());
        }
    }

    public static List<Doctor> loadDoctors() {
        List<Doctor> list = new ArrayList<>();
        File file = new File(Constants.DOCTORS_CSV);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;
                Doctor d = new Doctor(
                        parts[0].trim(), parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        parts[3].trim(), parts[4].trim(),
                        Specialization.valueOf(parts[5].trim()), parts[6].trim());
                d.setAvailable(Boolean.parseBoolean(parts[7].trim()));
                list.add(d);
            }
            System.out.println("[CSVUtil] Loaded " + list.size() + " doctors.");
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error loading doctors: " + e.getMessage());
        }
        return list;
    }

    // ─── APPOINTMENTS ─────────────────────────────────────────────────────────

    public static void saveAppointments(List<Appointment> appointments) {
        createDataDir();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(Constants.APPOINTMENTS_CSV))) {
            bw.write("appointmentId,patientId,doctorId,dateTime,status,notes,billAmount");
            bw.newLine();
            for (Appointment a : appointments) {
                bw.write(String.join(",",
                        escape(a.getAppointmentId()),
                        escape(a.getPatientId()),
                        escape(a.getDoctorId()),
                        a.getAppointmentDateTime().toString(),
                        a.getStatus().name(),
                        escape(a.getNotes()),
                        String.valueOf(a.getBillAmount())));
                bw.newLine();
            }
            System.out.println("[CSVUtil] Saved " + appointments.size() + " appointments.");
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error saving appointments: " + e.getMessage());
        }
    }

    public static List<Appointment> loadAppointments() {
        List<Appointment> list = new ArrayList<>();
        File file = new File(Constants.APPOINTMENTS_CSV);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                String[] parts = line.split(",", -1);
                if (parts.length < 7) continue;
                Appointment a = new Appointment(
                        parts[0].trim(), parts[1].trim(), parts[2].trim(),
                        LocalDateTime.parse(parts[3].trim()),
                        parts[5].trim());
                a.setStatus(AppointmentStatus.valueOf(parts[4].trim()));
                a.setBillAmount(Double.parseDouble(parts[6].trim()));
                list.add(a);
            }
            System.out.println("[CSVUtil] Loaded " + list.size() + " appointments.");
        } catch (IOException e) {
            System.err.println("[CSVUtil] Error loading appointments: " + e.getMessage());
        }
        return list;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace(",", ";"); // simple escape: replace commas
    }

    private static void createDataDir() {
        try {
            Files.createDirectories(Paths.get(Constants.DATA_DIR));
        } catch (IOException e) {
            System.err.println("[CSVUtil] Could not create data directory: " + e.getMessage());
        }
    }
}