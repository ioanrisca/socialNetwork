package repository.db;

import domain.Friendship;
import domain.validators.Validator;
import repository.Repository;

/**
 * Repository implementation for managing Friendship persistence in a relational database.
 * Skeletons are prepared for future JDBC integration.
 */
public class FriendshipDbRepository implements Repository<Integer, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new FriendshipDbRepository with validation and database connection parameters.
     *
     * @param validator the validator used to validate Friendship entities
     * @param url       the JDBC connection URL for the database
     * @param user      the database username
     * @param password  the database password
     */
    public FriendshipDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds and returns a Friendship entity by their id.
     *
     * @param id the id of the friendship to find; must not be null
     * @return the Friendship entity with the specified id, or null if not found
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Friendship findOne(Integer id) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Retrieves all Friendship entities stored in the database.
     *
     * @return an Iterable containing all persisted friendships
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Persists a new Friendship entity into the database.
     *
     * @param entity the Friendship entity to be saved; must not be null
     * @return null if the entity was saved successfully, or the existing entity if the ID already exists
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Deletes a Friendship entity from the database by their id.
     *
     * @param id the id of the friendship to be removed; must not be null
     * @return the deleted Friendship entity, or null if no user with that username existed
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Friendship delete(Integer id) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    /**
     * Updates an existing Friendship entity in the database.
     *
     * @param entity the Friendship entity containing updated data; must not be null
     * @return null if the friendship was updated successfully, or the entity if it does not exist
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }
}