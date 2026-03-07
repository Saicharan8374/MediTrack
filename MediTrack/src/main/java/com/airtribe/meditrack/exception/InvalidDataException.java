package main.java.com.airtribe.meditrack.exception;

/**
 * Thrown when input data fails validation checks.
 * Demonstrates custom checked-style exception with field tracking.
 */
public class InvalidDataException extends RuntimeException {

    private final String fieldName;
    private final Object rejectedValue;

    public InvalidDataException(String fieldName, Object rejectedValue, String message) {
        super(String.format("Invalid data for field '%s' with value '%s': %s",
                fieldName, rejectedValue, message));
        this.fieldName     = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public InvalidDataException(String message) {
        super(message);
        this.fieldName     = "unknown";
        this.rejectedValue = null;
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName     = "unknown";
        this.rejectedValue = null;
    }

    public String getFieldName()      { return fieldName; }
    public Object getRejectedValue()  { return rejectedValue; }
}
