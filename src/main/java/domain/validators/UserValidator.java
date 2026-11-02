package domain.validators;

import domain.User;

/**
 * Validator specific pentru entitatea Utilizator.
 */
public class UserValidator implements Validator<User> {
    /**
     *
     * @param entity entitatea de validat
     */
    @Override
    public void validate(User entity) {
        if (entity == null) {
            throw new ValidationException("Entity is null!");
        }

        StringBuilder errors = new StringBuilder();

        if(entity.getUsername().isBlank()){
            errors.append("Username is blank!");
        }

        if(isNameValid(entity.getFirstname())){
            errors.append("Firstname is not valid!");
        }
        if(isNameValid(entity.getLastname())){
            errors.append("Lastname is not valid!");
        }

        if(!errors.isEmpty()){
            throw new ValidationException(errors.toString().trim());
        }
    }

    /**
     *
     * @param name stringul ce va fi validat
     * @return true daca stringul e valid
     *          false altfel
     */
    private boolean isNameValid(String name){
        return name == null || !Character.isUpperCase(name.charAt(0));
    }
}
