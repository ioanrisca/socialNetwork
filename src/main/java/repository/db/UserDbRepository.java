package repository.db;

import domain.User;
import domain.validators.Validator;
import repository.Repository;

/**
 * Repository implementation for managing User persistence in a relational database.
 * Skeletons are prepared for future JDBC integration.
 */
public class UserDbRepository implements Repository<String, User> {
    private final Validator<User> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new UserDbRepository with validation and database connection parameters.
     *
     * @param validator the validator used to validate User entities
     * @param url       the JDBC connection URL for the database
     * @param user      the database username
     * @param password  the database password
     */
    public UserDbRepository(Validator<User> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds and returns a User entity by their username.
     *
     * @param username the username of the user to find; must not be null
     * @return the User entity with the specified username, or null if not found
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User findOne(String username) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Retrieves all User entities stored in the database.
     *
     * @return an Iterable containing all persisted users
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Persists a new User entity into the database.
     *
     * @param entity the User entity to be saved; must not be null
     * @return null if the entity was saved successfully, or the existing entity if the ID already exists
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User save(User entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Deletes a User entity from the database by their username.
     *
     * @param username the username of the user to be removed; must not be null
     * @return the deleted User entity, or null if no user with that username existed
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User delete(String username) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Updates an existing User entity in the database.
     *
     * @param entity the User entity containing updated data; must not be null
     * @return null if the user was updated successfully, or the entity if it does not exist
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User update(User entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }
}