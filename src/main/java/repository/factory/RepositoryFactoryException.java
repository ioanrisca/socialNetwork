package repository.factory;

public class RepositoryFactoryException extends RuntimeException {
    /**
     *
     * @param message - descrierea erorii
     */
    public RepositoryFactoryException(String message) {
        super(message);
    }

    /**
     *
     * @param message - descrierea erorii
     * @param cause - exceptia care a cauzat aruncarea noii exceptii
     */
    public RepositoryFactoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
