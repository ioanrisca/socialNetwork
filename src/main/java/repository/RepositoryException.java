package repository;
/**
 * Excepție personalizată pentru erorile din repository.
 */
public class RepositoryException extends RuntimeException {
    /**
     *
     * * @param message - descrierea erorii de validare
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     *
     * @param message - descrierea erorii de validare
     * @param cause - exceptia care a cauzat aruncarea noii exceptii
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
