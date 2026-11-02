package repository.file;

import domain.User;
import domain.validators.Validator;

/**
 * File repository implementation for User entities.
 * Manages file persistence with the format: username;firstName;lastName.
 */
public class UserFileRepository extends AbstractFileRepository<String, User> {

    /**
     * Constructs a new UserFileRepository and loads data from the specified file.
     *
     * @param validator the validator used to validate User entities
     * @param fileName  the path to the text file used for persistence
     */
    public UserFileRepository(Validator<User> validator, String fileName) {
        super(validator, fileName);
    }

    /**
     * Extracts a User entity from a delimited line read from the file.
     *
     * @param line the line from the file in the format username;firstName;lastName
     * @return the User entity created from the parsed line
     * @throws IllegalArgumentException if the line does not contain exactly three fields
     */
    @Override
    protected User extractEntity(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("Incorrect number of fields: " + fields.length);
        }
        User user = new User(fields[0], fields[1], fields[2]);
        return user;
    }

    /**
     * Converts a User entity into a delimited string representation for file storage.
     *
     * @param entity the User entity to be converted
     * @return the formatted string to be written into the file
     */
    @Override
    protected String createEntityAsString(User entity) {
        return entity.getUsername() + ";" + entity.getFirstname() + ";" + entity.getLastname();
    }
}