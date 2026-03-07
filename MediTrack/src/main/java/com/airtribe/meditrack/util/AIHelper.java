package main.java.com.airtribe.meditrack.util;

import main.java.com.airtribe.meditrack.entity.Doctor;
import main.java.com.airtribe.meditrack.entity.Patient;
import main.java.com.airtribe.meditrack.enums.Specialization;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AIHelper (optional) — provides simulated AI-driven suggestions.
 * Demonstrates Java 8 streams and lambdas.
 */
public class AIHelper {

    private AIHelper() {}

    /**
     * Suggest a specialization based on symptom keywords.
     * Simplified rule-based matching (simulates AI).
     */
    public static Specialization suggestSpecialization(String symptoms) {
        String lower = symptoms.toLowerCase();
        if (contains(lower, "heart", "chest", "cardiac", "palpitation")) return Specialization.CARDIOLOGIST;
        if (contains(lower, "skin", "rash", "acne", "eczema"))           return Specialization.DERMATOLOGIST;
        if (contains(lower, "headache", "brain", "nerve", "seizure"))    return Specialization.NEUROLOGIST;
        if (contains(lower, "bone", "joint", "fracture", "ortho"))       return Specialization.ORTHOPEDIC;
        if (contains(lower, "child", "baby", "infant", "pediatric"))     return Specialization.PEDIATRICIAN;
        if (contains(lower, "mental", "depression", "anxiety", "stress")) return Specialization.PSYCHIATRIST;
        if (contains(lower, "eye", "vision", "optic", "cataract"))       return Specialization.OPHTHALMOLOGIST;
        if (contains(lower, "ear", "throat", "nose", "ent"))             return Specialization.ENT_SPECIALIST;
        if (contains(lower, "gynec", "pregnancy", "uterus", "ovary"))    return Specialization.GYNECOLOGIST;
        return Specialization.GENERAL_PHYSICIAN; // default
    }

    /**
     * Suggest available doctors for a given specialization — uses streams.
     */
    public static List<Doctor> suggestDoctors(List<Doctor> doctors, Specialization spec) {
        return doctors.stream()
                .filter(d -> d.getSpecialization() == spec && d.isAvailable())
                .sorted((a, b) -> a.getName().compareTo(b.getName()))
                .collect(Collectors.toList());
    }

    /**
     * Get a health tip based on age — simulated AI advice.
     */
    public static String getHealthTip(Patient patient) {
        int age = patient.getAge();
        if (age < 18)  return "Ensure regular vaccination and annual pediatric check-ups.";
        if (age < 40)  return "Maintain a balanced diet and exercise for at least 30 minutes daily.";
        if (age < 60)  return "Schedule annual health screenings for blood pressure and cholesterol.";
        return "Regular cardiac and bone density checks are recommended for your age group.";
    }

    private static boolean contains(String text, String... keywords) {
        for (String kw : keywords) if (text.contains(kw)) return true;
        return false;
    }
}

