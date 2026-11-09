package domain.validators;

/**
 * Interfața generică pentru implementarea Strategy Pattern în validarea datelor.
 * @param <T> tipul entității care urmează să fie validată
 */
@FunctionalInterface
public interface Validator<T> {
    /**
     * Validează o entitate.
     * @param entity entitatea de validat
     * @throws ValidationException dacă entitatea nu respectă regulile de business
     */
    void validate(T entity);

    default Validator<T>andThen(Validator<T> next) {
        if(next == null) {
            throw new IllegalArgumentException("Next validator cannot be null!");
        }
        return entity -> {
            this.validate(entity);
            next.validate(entity);
        };
    }
}
