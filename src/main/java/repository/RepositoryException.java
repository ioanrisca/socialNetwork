package repository;

/**
 * Custom runtime exception thrown when an operation fails within the repository layer.
 * Encapsulates persistence, data access, and storage-related errors.
 */
public class RepositoryException extends RuntimeException {

    /**
     * Constructs a new {@code RepositoryException} with the specified detail message.
     *
     * @param message the detailed description of the repository error
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code RepositoryException} with the specified detail message and cause.
     *
     * @param message the detailed description of the repository error
     * @param cause   the underlying cause (such as an {@link java.sql.SQLException} or I/O failure) that triggered this exception
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
