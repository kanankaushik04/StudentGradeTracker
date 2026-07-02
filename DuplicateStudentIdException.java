

/**
 * Custom checked exception thrown when the user tries to add a
 * student whose ID already exists in the system.
 *
 * Student IDs must be unique, similar to a primary key in a database.
 */
public class DuplicateStudentIdException extends Exception {

    public DuplicateStudentIdException(String message) {
        super(message);
    }
}
