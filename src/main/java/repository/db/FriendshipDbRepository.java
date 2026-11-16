package repository.db;

import domain.Friendship;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository implementation for managing Friendship persistence in a relational database.
 * Skeletons are prepared for future JDBC integration.
 */
public class FriendshipDbRepository implements Repository<Integer, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String username;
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
        this.username = user;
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
        if (id == null) throw new IllegalArgumentException("ID cannot be null");
        String sql = "SELECT * FROM friendships WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int id1 = resultSet.getInt("id_user1");
                    int id2 = resultSet.getInt("id_user2");
                    LocalDateTime date = resultSet.getTimestamp("friends_from").toLocalDateTime();
                    Friendship f = new Friendship(id1, id2, date);
                    f.setId(resultSet.getInt("id"));
                    return f;
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error while reading the friendship", e);
        }
        return null;
    }

    /**
     * Retrieves all Friendship entities stored in the database.
     *
     * @return an Iterable containing all persisted friendships
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Iterable<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT * FROM friendships";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int id1 = resultSet.getInt("id_user1");
                int id2 = resultSet.getInt("id_user2");
                LocalDateTime date = resultSet.getTimestamp("friends_from").toLocalDateTime();
                Friendship f = new Friendship(id1, id2, date);
                f.setId(resultSet.getInt("id"));
                friendships.add(f);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error while reading the friendships", e);
        }
        return friendships;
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
        if (entity == null) throw new IllegalArgumentException("Entity cannot be null");
        validator.validate(entity);

        String sql = "INSERT INTO friendships (id, id_user1, id_user2, friends_from) VALUES (?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, entity.getId());
            statement.setInt(2, entity.getIdUser1());
            statement.setInt(3, entity.getIdUser2());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getDateFrom()));

            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Eroare while adding the friendship", e);
        }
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
        if (id == null) throw new IllegalArgumentException("ID cannot be null");
        Friendship fToDelete = findOne(id);
        if (fToDelete == null) return null;

        String sql = "DELETE FROM friendships WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
            return fToDelete;
        } catch (SQLException e) {
            throw new RepositoryException("Error while deleting the friendship", e);
        }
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
        if (entity == null) throw new IllegalArgumentException("Entity cannot be null");
        validator.validate(entity);

        String sql = "UPDATE friendships SET id_user1 = ?, id_user2 = ?, friends_from = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entity.getIdUser1());
            statement.setInt(2, entity.getIdUser2());
            statement.setTimestamp(3, Timestamp.valueOf(entity.getDateFrom()));
            statement.setInt(4, entity.getId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return entity;
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Error while updating the friendship", e);
        }
    }
}