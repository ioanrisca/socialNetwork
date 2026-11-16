package repository.file;

import domain.User;
import domain.validators.Validator;
import repository.RepositoryException;

import java.util.stream.StreamSupport;

/**
 * File repository implementation for User entities.
 * Manages file persistence with the format: id;username;firstName;lastName.
 */
public class UserFileRepository extends AbstractFileRepository<Integer, User> {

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
     * Saves a {@link User} entity to the file-based repository.
     * If the provided entity does not have an ID (ID is null), a new sequential ID
     * is automatically generated based on the highest existing ID before saving.
     * After successfully saving the entity in memory, the changes are written to the underlying file.
     *
     * @param entity the {@link User} entity to be persisted; must not be null
     * @return null if the entity was stored successfully, or the existing entity if an entity with this ID is already present
     * @throws repository.RepositoryException if the provided entity is null or an error occurs during file I/O
     * @throws domain.validators.ValidationException if the entity fails domain validation rules
     */
    @Override
    public User save(User entity) {

        boolean usernameExists = StreamSupport.stream(super.findAll().spliterator(), false)
                .anyMatch(u -> u.getUsername().equals(entity.getUsername()));

        if (usernameExists) {
            throw new RepositoryException("Un utilizator cu acest username există deja!");
        }

        if (entity.getId() == null) {
            Integer nextId = StreamSupport.stream(super.findAll().spliterator(), false)
                    .map(User::getId)
                    .max(Integer::compareTo)
                    .orElse(0) + 1;
            entity.setId(nextId);
        }

        User result = super.save(entity);

        if (result == null) {
           super.writeToFile();
        }

        return result;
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
        if (fields.length != 4) {
            throw new IllegalArgumentException("Incorrect number of fields: " + fields.length);
        }

        String username = fields[1];

        boolean usernameExists = StreamSupport.stream(super.findAll().spliterator(), false)
                .anyMatch(u -> u.getUsername().equals(username));

        if (usernameExists) {
            throw new IllegalArgumentException("Duplicated username: (" + username + ")");
        }

        User user = new User(fields[1], fields[2], fields[3]);
        user.setId(Integer.parseInt(fields[0]));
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
        return entity.getId() + ";" + entity.getUsername() + ";" + entity.getFirstname() + ";" + entity.getLastname();
    }
}