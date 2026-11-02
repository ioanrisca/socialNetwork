package domain.validators;

import domain.Friendship;

/**
 * Validator specific pentru entitatea Prietenie.
 */
public class FriendshipValidator implements Validator<Friendship> {
    /**
     *
     * @param entity entitatea de validat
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
