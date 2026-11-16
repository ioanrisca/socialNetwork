package repository.db;

import domain.User;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryException;
import repository.factory.RepositoryFactoryException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository implementation for managing User persistence in a relational database.
 * Skeletons are prepared for future JDBC integration.
 */
public class UserDbRepository implements Repository<Integer, User> {
    private final Validator<User> validator;
    private final String url;
    private final String username;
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
        this.username = user;
        this.password = password;
    }

    /**
     * Finds and returns a User entity by their username.
     *
     * @param id the id of the user to find; must not be null
     * @return the User entity with the specified id, or null if not found
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User findOne(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID cannot be null");

        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String username = resultSet.getString("username");
                    String firstName = resultSet.getString("first_name");
                    String lastName = resultSet.getString("last_name");
                    User user = new User(username, firstName, lastName);
                    user.setId(resultSet.getInt("id"));
                    return user;
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error while fetching user with id: " + id, e);
        }
        return null;
    }

    /**
     * Retrieves all User entities stored in the database.
     *
     * @return an Iterable containing all persisted users
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public Iterable<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String username = resultSet.getString("username");
                String firstName = resultSet.getString("first_name");
                String lastName = resultSet.getString("last_name");
                User user = new User(username, firstName, lastName);
                user.setId(resultSet.getInt("id"));
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error while reading users", e);
        }
        return users;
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
        if (entity == null) throw new IllegalArgumentException("Entity cannot be null");
        validator.validate(entity);

        String sql = "INSERT INTO users (username, first_name, last_name) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, entity.getUsername());
            statement.setString(2, entity.getFirstname());
            statement.setString(3, entity.getLastname());

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getInt(1));
                    }
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Error while saving the user", e);
        }
        return entity;
    }

    /**
     * Deletes a User entity from the database by their username.
     *
     * @param id the id of the user to be removed; must not be null
     * @return the deleted User entity, or null if no user with that id existed
     * @throws UnsupportedOperationException until JDBC implementation is added
     */
    @Override
    public User delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID cannot be null");

        User userToDelete = findOne(id);
        if (userToDelete == null) return null;

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
            return userToDelete;
        } catch (SQLException e) {
            throw new RepositoryException("Error while deleting the user from the database", e);
        }
    }

    /**
     * Updates an existing User entity in the database.
     *
     * @param entity the User entity containing updated data; must not be null
     * @return null if the user was updated successfully, or the entity if it does not exist
     */
    @Override
    public User update(User entity) {
        if (entity == null) throw new IllegalArgumentException("Entity cannot be null");
        validator.validate(entity);

        String sql = "UPDATE users SET username = ?, first_name = ?, last_name = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entity.getUsername());
            statement.setString(2, entity.getFirstname());
            statement.setString(3, entity.getLastname());
            statement.setInt(4, entity.getId());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                return entity;
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Error while updating the user", e);
        }
    }
}