package main.java.com.airtribe.meditrack.util;

import main.java.com.airtribe.meditrack.exception.InvalidDataException;

import java.util.regex.Pattern;

/**
 * Centralised validation utility for MediTrack.
 * All validation logic lives here — services delegate to this class.
 */
public class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[6-9]\\d{9}$"); // Indian mobile numbers
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z .'-]{2,60}$");

    private Validator() {} // utility class — no instantiation

    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("name", name, "Name must not be empty.");
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            throw new InvalidDataException("name", name, "Name contains invalid characters.");
        }
    }

    public static void validateAge(int age) {
        if (age < 0 || age > 150) {
            throw new InvalidDataException("age", age, "Age must be between 0 and 150.");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidDataException("email", email, "Email must not be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidDataException("email", email, "Invalid email format.");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidDataException("phone", phone, "Phone must not be empty.");
        }
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidDataException("phone", phone, "Invalid Indian phone number (10 digits starting 6-9).");
        }
    }

    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new InvalidDataException(fieldName, null, fieldName + " must not be null.");
        }
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName, value, fieldName + " must not be empty.");
        }
    }

    public static void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new InvalidDataException(fieldName, value, fieldName + " must be positive.");
        }
    }

    public static void validateId(String id, String prefix) {
        if (id == null || !id.startsWith(prefix)) {
            throw new InvalidDataException("id", id, "ID must start with prefix: " + prefix);
        }
    }
}
