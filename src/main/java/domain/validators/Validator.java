package domain.validators;

/**
 * Generic functional interface implementing the Strategy Pattern for domain entity validation.
 * Supports chaining multiple validation steps sequentially.
 *
 * @param <T> the type of entity to be validated
 */
@FunctionalInterface
public interface Validator<T> {

    /**
     * Validates a given entity against domain rules.
     *
     * @param entity the entity instance to validate
     * @throws ValidationException if the entity violates any validation rule
     */
    void validate(T entity);

    /**
     * Returns a composed {@code Validator} that performs, in sequence, this validation
     * followed by the {@code next} validation.
     *
     * @param next the next {@code Validator} to execute after this one
     * @return a composed {@code Validator} executing both checks sequentially
     * @throws IllegalArgumentException if {@code next} is {@code null}
     */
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
