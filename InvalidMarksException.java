

/**
 * Custom checked exception thrown when a student's marks
 * fall outside the valid range (0 - 100).
 *
 * Using a custom exception (instead of a generic one) makes the
 * error handling more readable and self-documenting.
 */
public class InvalidMarksException extends Exception {

    public InvalidMarksException(String message) {
        super(message);
    }
}
