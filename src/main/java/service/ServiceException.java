package service;

/**
 * Excepție personalizată pentru erorile din service.
 */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
