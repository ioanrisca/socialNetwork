package domain.validators;

/**
 * Custom runtime exception thrown when an entity fails domain validation rules.
 */
public class ValidationException extends RuntimeException {
    /**
     * Constructs a new {@code ValidationException} with the specified detail message.
     *
     * @param message the detailed description of the validation failure
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code ValidationException} with the specified detail message and cause.
     *
     * @param message the detailed description of the validation failure
     * @param cause   the underlying cause that triggered this exception
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
