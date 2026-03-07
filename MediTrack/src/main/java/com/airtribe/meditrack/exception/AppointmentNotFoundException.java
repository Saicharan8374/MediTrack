package main.java.com.airtribe.meditrack.exception;

/**
 * Thrown when an appointment cannot be found by its ID.
 * Demonstrates custom exception with chaining support.
 */
public class AppointmentNotFoundException extends RuntimeException {

    private final String appointmentId;

    public AppointmentNotFoundException(String appointmentId) {
        super("Appointment not found with ID: " + appointmentId);
        this.appointmentId = appointmentId;
    }

    public AppointmentNotFoundException(String appointmentId, Throwable cause) {
        super("Appointment not found with ID: " + appointmentId, cause);
        this.appointmentId = appointmentId;
    }

    public String getAppointmentId() { return appointmentId; }
}
