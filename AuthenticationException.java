package blooddonor.exception;

/** Thrown when admin authentication fails. */
public class AuthenticationException extends BloodDonorException {
    public AuthenticationException(String message) {
        super(message);
    }
}
