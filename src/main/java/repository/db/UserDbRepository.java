package repository.db;

import domain.User;
import domain.validators.Validator;
import repository.RepositoryException;
import repository.UserRepository;
import util.Page;
import util.Pageable;
import util.Sort;

import java.sql.*;
import java.util.*;

/**
 * JDBC-based repository implementation for managing {@link User} persistence in a PostgreSQL database.
 * Supports standard CRUD operations as well as paginated and sorted queries.
 */
public class UserDbRepository implements UserRepository {
    private final Validator<User> validator;
    private final String url;
    private final String username;
    private final String password;

    /**
     * Whitelist mapping allowed sort field names to their corresponding SQL column names
     * to prevent SQL injection in dynamic ORDER BY clauses.
     */
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "username", "username",
            "firstname", "first_name",
            "lastname", "last_name",
            "first_name", "first_name",
            "last_name", "last_name"
    );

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
     * Finds and returns a User entity by their unique ID.
     *
     * @param id the ID of the user to find; must not be null
     * @return the User entity with the specified ID, or null if not found
     * @throws IllegalArgumentException if the given ID is null
     * @throws RepositoryException      if a database access error occurs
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
     * @throws RepositoryException if a database access error occurs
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
     * Persists a new User entity into the database and populates its database-generated ID.
     *
     * @param entity the User entity to be saved; must not be null
     * @return null if the entity was saved successfully, or the entity if saving failed
     * @throws IllegalArgumentException if the given entity is null
     * @throws RepositoryException      if a database access error or constraint violation occurs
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
     * Deletes a User entity from the database by their unique ID.
     *
     * @param id the ID of the user to be removed; must not be null
     * @return the deleted User entity, or null if no user with that ID existed
     * @throws IllegalArgumentException if the given ID is null
     * @throws RepositoryException      if a database access error occurs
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
     * @throws IllegalArgumentException if the given entity is null
     * @throws RepositoryException      if a database access error occurs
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

    /**
     * Counts the total number of users in the database using an existing connection.
     *
     * @param connection an active JDBC connection
     * @return the total number of user records
     * @throws SQLException if a database access error occurs
     */
    private int count(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM users";
        try (PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {
                int totalNumberOfUsers = 0;
                if (resultSet.next()) {
                    totalNumberOfUsers = resultSet.getInt("count");
                }
                return totalNumberOfUsers;
        }
    }

    /**
     * Fetches a single page of users ordered by ID using an existing connection.
     *
     * @param connection an active JDBC connection
     * @param pageable   the pagination parameters (page number and page size)
     * @return a list of User entities on the requested page
     * @throws SQLException if a database access error occurs
     */
    private List<User> findAllOnPage(Connection connection, Pageable pageable) throws SQLException {
        List<User> usersOnPage = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pageable.getPageSize());
            statement.setInt(2, pageable.getPageSize() * pageable.getPageNumber());
            try(ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    User user = new User(resultSet.getString("username"),
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name"));
                    user.setId(resultSet.getInt("id"));
                    usersOnPage.add(user);
                }
            }
        }
        return usersOnPage;
    }

    /**
     * Retrieves a page of User entities ordered by ID along with the total element count.
     * Both the count and page queries are executed on the same database connection.
     *
     * @param pageable the pagination parameters; must not be null
     * @return a {@link Page} containing the users on the requested page and the total user count
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Page<User> findAllOnPage(Pageable pageable) {
        if (pageable == null) throw new IllegalArgumentException("Pageable cannot be null");

        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            int totalNumberOfUsers = count(connection);
            List<User> usersOnPage;
            if (totalNumberOfUsers > 0) {
                usersOnPage = findAllOnPage(connection, pageable);
            } else {
                usersOnPage = new ArrayList<>();
            }
            return new Page<>(usersOnPage, totalNumberOfUsers);
        } catch (SQLException e) {
            throw new RepositoryException("Error while fetching users: ", e);
        }
    }

    /**
     * Retrieves a sorted page of User entities along with the total element count.
     * Uses a column whitelist to safely construct the ORDER BY clause.
     *
     * @param pageable the pagination parameters; must not be null
     * @param sort     the sorting criteria (field name and direction); must not be null
     * @return a {@link Page} containing the sorted users on the requested page and the total user count
     * @throws IllegalArgumentException if pageable or sort is null
     * @throws RepositoryException      if the sort field is invalid or a database access error occurs
     */
    @Override
    public Page<User> findAllOnPage(Pageable pageable, Sort sort) {
        if (pageable == null) throw new IllegalArgumentException("Pageable cannot be null");
        if(sort == null) throw new IllegalArgumentException("Sort cannot be null");

        String field = sort.field() == null ? "" :sort.field().toLowerCase();
        String column = SORT_COLUMNS.get(field);
        if (column == null) {
            throw new RepositoryException("Sort field " + field + " not found");
        }

        String sql = "SELECT * FROM users ORDER BY " + column + (sort.ascending() ?  " ASC" : " DESC")
                + ", id LIMIT ? OFFSET ?";
        try(Connection connection = DriverManager.getConnection(url, username, password)){
            int totalNumberOfUsers = count(connection);
            List<User> usersOnPage = new ArrayList<>();
            try(PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, pageable.getPageSize());
                statement.setInt(2, pageable.getPageSize() * pageable.getPageNumber());
                try(ResultSet resultSet = statement.executeQuery()) {
                    while(resultSet.next()) {
                        User user = new User(resultSet.getString("username"),
                                resultSet.getString("first_name"),
                                resultSet.getString("last_name"));
                        user.setId(resultSet.getInt("id"));
                        usersOnPage.add(user);
                    }
                }
            }
            return new Page<>(usersOnPage, totalNumberOfUsers);
        } catch (SQLException e) {
            throw new RepositoryException("Sorted pagination failed:  ", e);
        }
    }
}