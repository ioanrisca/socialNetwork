package domain.validators;

import domain.Friendship;

/**
 * Validator implementation responsible for checking the integrity and validity of {@link Friendship} entities.
 * Ensures relational identifiers are present and distinct before persistence.
 */
public class FriendshipValidator implements Validator<Friendship> {

    /**
     * Validates a {@link Friendship} entity against business constraints.
     * Ensures neither participant identifier is null and that users cannot form a friendship with themselves.
     *
     * @param entity the {@link Friendship} entity to be validated
     * @throws ValidationException if {@code entity} has null user identifiers or if both identifiers are identical
     */
    @Override
    public void validate(Friendship entity) {
        if(entity.getIdUser1() == null || entity.getIdUser2() == null){
            throw new ValidationException("IDs must not be empty!");
        }

        if(entity.getIdUser1().equals(entity.getIdUser2())){
            throw new ValidationException("IDs must not be equal!");
        }
    }
}
