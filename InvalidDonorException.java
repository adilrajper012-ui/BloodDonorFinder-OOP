package blooddonor.exception;

/** Thrown when donor validation fails (age, required fields, etc.). */
public class InvalidDonorException extends BloodDonorException {
    public InvalidDonorException(String message) {
        super(message);
    }
}
