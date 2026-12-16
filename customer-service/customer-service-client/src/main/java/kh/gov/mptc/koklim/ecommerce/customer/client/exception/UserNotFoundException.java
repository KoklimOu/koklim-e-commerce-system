package kh.gov.mptc.koklim.ecommerce.customer.client.exception;

/**
 * user-service answered, and the user does not exist (HTTP 404).
 * Not the same as {@link UserServiceUnavailableException}, where we got no usable answer.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
