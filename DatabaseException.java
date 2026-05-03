package blooddonor.exception;

/** Thrown when a JDBC/database operation fails. */
public class DatabaseException extends BloodDonorException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
