package domain.validators;

/**
 * Excepție personalizată pentru erorile de validare ale entităților.
 */
public class ValidationException extends RuntimeException {
    /**
     *
     * @param message - descrierea erorii de valiadre
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     *
     * @param message - descrierea erorii de validare
     * @param cause -exceptia care a cauzat aruncarea noii exceptii
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
