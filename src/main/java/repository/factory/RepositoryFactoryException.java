package repository.factory;

/**
 * Custom runtime exception thrown when the repository factory encounters an error
 * while creating or configuring repository instances.
 */
public class RepositoryFactoryException extends RuntimeException {

    /**
     * Constructs a new {@code RepositoryFactoryException} with the specified detail message.
     *
     * @param message the detailed description of the factory initialization error
     */
    public RepositoryFactoryException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code RepositoryFactoryException} with the specified detail message and cause.
     *
     * @param message the detailed description of the factory initialization error
     * @param cause   the underlying cause that triggered this exception
     */
    public RepositoryFactoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
