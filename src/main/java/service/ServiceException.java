package service;

/**
 * Custom runtime exception thrown when an operation fails within the service layer.
 * Encapsulates business logic violations, state conflicts, and service-level workflow errors.
 */
public class ServiceException extends RuntimeException {

    /**
     * Constructs a new {@code ServiceException} with the specified detail message.
     *
     * @param message the detailed description of the service error
     */
    public ServiceException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code ServiceException} with the specified detail message and cause.
     *
     * @param message the detailed description of the service error
     * @param cause   the underlying cause that triggered this exception
     */
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
