package blooddonor.exception;

/**
 * Base exception for all Blood Donor System errors.
 * Demonstrates custom exception hierarchy (OOP: Inheritance).
 */
public class BloodDonorException extends Exception {
    public BloodDonorException(String message) {
        super(message);
    }
    public BloodDonorException(String message, Throwable cause) {
        super(message, cause);
    }
}
