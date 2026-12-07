package domain.validators;

import domain.User;

/**
 * Validator implementation responsible for checking the integrity and validity of {@link User} entities.
 * Ensures required user fields adhere to domain constraints before persistence.
 */
public class UserValidator implements Validator<User> {

    /**
     * Validates a {@link User} entity against established business rules.
     * Accumulates all validation errors and throws an exception if any rule is violated.
     *
     * @param entity the {@link User} entity to be validated
     * @throws ValidationException if {@code entity} is null, if the username is blank,
     *                             or if the first/last name does not start with an uppercase letter
     */
    @Override
    public void validate(User entity) {
        if (entity == null) {
            throw new ValidationException("Entity is null!");
        }

        StringBuilder errors = new StringBuilder();

        if(entity.getUsername() == null || entity.getUsername().isBlank()){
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
     * Checks whether a name attribute fails the validation criteria.
     * A name is considered invalid if it is {@code null} or does not begin with an uppercase letter.
     *
     * @param name the name string to evaluate
     * @return {@code true} if the name is invalid, {@code false} if it begins with an uppercase letter
     */
    private boolean isNameValid(String name){
        return name == null || name.isEmpty() || !Character.isUpperCase(name.charAt(0));
    }
}
