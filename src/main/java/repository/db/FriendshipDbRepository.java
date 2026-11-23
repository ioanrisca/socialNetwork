package repository.db;

import domain.Friendship;
import domain.User;
import domain.validators.Validator;
import repository.FriendshipRepository;
import repository.Repository;
import repository.RepositoryException;
import util.Page;
import util.Pageable;
import util.Sort;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * JDBC-based repository implementation for managing {@link Friendship} persistence in a PostgreSQL database.
 * Supports standard CRUD operations, paginated/sorted queries, and paginated retrieval of a user's friends.
 */
public class FriendshipDbRepository implements FriendshipRepository {
    private final Validator<Friendship> validator;
    private final String url;
    private final String username;
    private final String password;

    /**
     * Whitelist mapping allowed sort field names to their corresponding SQL column names
     * to prevent SQL injection in dynamic ORDER BY clauses.
     */
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "id_user1", "id_user1",
            "id_user2", "id_user2",
            "friends_from", "friends_from",
            "date", "friends_from"
    );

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
     * Finds and returns a Friendship entity by its unique ID.
     *
     * @param id the ID of the friendship to find; must not be null
     * @return the Friendship entity with the specified ID, or null if not found
     * @throws RepositoryException if the given ID is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Friendship findOne(Integer id) {
        if (id == null) throw new RepositoryException("ID cannot be null");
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
     * @throws RepositoryException if a database access error occurs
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
     * @return null if the entity was saved successfully
     * @throws IllegalArgumentException if the given entity is null
     * @throws RepositoryException      if a database access error or constraint violation occurs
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
            throw new RepositoryException("Error while adding the friendship", e);
        }
    }

    /**
     * Deletes a Friendship entity from the database by its unique ID.
     *
     * @param id the ID of the friendship to be removed; must not be null
     * @return the deleted Friendship entity, or null if no friendship with that ID existed
     * @throws IllegalArgumentException if the given ID is null
     * @throws RepositoryException      if a database access error occurs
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
     * @throws IllegalArgumentException if the given entity is null
     * @throws RepositoryException      if a database access error occurs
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

    /**
     * Counts the total number of friendships in the database using an existing connection.
     *
     * @param connection an active JDBC connection
     * @return the total number of friendship records
     * @throws SQLException if a database access error occurs
     */
    private int count(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM friendships";
        try (PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery()) {
            int totalNumberOfFrinedships = 0;
            while (resultSet.next()) {
                totalNumberOfFrinedships = resultSet.getInt("count");
            }
            return totalNumberOfFrinedships;
        }
    }

    /**
     * Fetches a single page of friendships ordered by ID using an existing connection.
     *
     * @param connection an active JDBC connection
     * @param pageable   the pagination parameters (page number and page size)
     * @return a list of Friendship entities on the requested page
     * @throws SQLException if a database access error occurs
     */
    private List<Friendship> findAllOnPage(Connection connection, Pageable pageable) throws SQLException {
        List<Friendship> friendshipsOnPage = new ArrayList<>();
        String sql = "SELECT * FROM friendships ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pageable.getPageSize());
            statement.setInt(2, pageable.getPageSize() * pageable.getPageNumber());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Friendship friendship = new Friendship(resultSet.getInt("id_user1"),
                            resultSet.getInt("id_user2"),
                            resultSet.getTimestamp("friends_from").toLocalDateTime());
                    friendship.setId(resultSet.getInt("id"));
                    friendshipsOnPage.add(friendship);
                }
            }
        }
        return friendshipsOnPage;
    }

    /**
     * Retrieves a page of Friendship entities ordered by ID along with the total element count.
     * Both the count and page queries are executed on the same database connection.
     *
     * @param pageable the pagination parameters; must not be null
     * @return a {@link Page} containing the friendships on the requested page and the total count
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Page<Friendship> findAllOnPage(Pageable pageable) {
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            int totalNumberOfFrinedships = count(connection);
            List<Friendship> friendshipsOnPage;
            if  (totalNumberOfFrinedships > 0) {
                friendshipsOnPage = findAllOnPage(connection, pageable);
            } else {
                friendshipsOnPage = new ArrayList<>();
            }
            return  new Page<>(friendshipsOnPage, totalNumberOfFrinedships);
        } catch (SQLException e) {
            throw new RepositoryException("Error while fetching friendships", e);
        }
    }

    /**
     * Retrieves a sorted page of Friendship entities along with the total element count.
     * Uses a column whitelist to safely construct the ORDER BY clause.
     *
     * @param pageable the pagination parameters; must not be null
     * @param sort     the sorting criteria (field name and direction); must not be null
     * @return a {@link Page} containing the sorted friendships on the requested page and the total count
     * @throws IllegalArgumentException if pageable or sort is null
     * @throws RepositoryException      if the sort field is invalid or a database access error occurs
     */
    @Override
    public Page<Friendship> findAllOnPage(Pageable pageable, Sort sort) {
        if (pageable == null || sort == null) {
            throw new IllegalArgumentException("Pageable and Sort cannot be null");
        }

        String field = sort.field() == null ? "" : sort.field().toLowerCase();
        String column = SORT_COLUMNS.get(field);
        if(column == null) {
            throw new RepositoryException("Sort field " + field + " not found");
        }

        String sql = "SELECT * FROM friendships ORDER BY  " + column + (sort.ascending() ? " ASC" : " DESC")
                + ", id LIMIT ? OFFSET ?";
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            int totalNumberOfFrinedships = count(connection);
            List<Friendship> friendshipsOnPage = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, pageable.getPageSize());
                statement.setInt(2, pageable.getPageSize() * pageable.getPageNumber());
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        Friendship friendship = new Friendship(resultSet.getInt("id_user1"),
                                resultSet.getInt("id_user2"),
                                resultSet.getTimestamp("friends_from").toLocalDateTime());
                        friendship.setId(resultSet.getInt("id"));
                        friendshipsOnPage.add(friendship);
                    }
                }
            }
            return new Page<>(friendshipsOnPage, totalNumberOfFrinedships);
        } catch (SQLException e) {
            throw new RepositoryException("Sorted pagination failed: ", e);
        }
    }

    /**
     * Retrieves a paginated list of {@link User} entities who are friends with the specified user.
     * Pagination is performed directly in SQL using a JOIN query, and the total friend count
     * is fetched on the same database connection.
     *
     * @param userId   the ID of the user whose friends are retrieved; must not be null
     * @param pageable the pagination parameters; must not be null
     * @return a {@link Page} containing the friends on the requested page and the total number of friends
     * @throws IllegalArgumentException if userId or pageable is null
     * @throws RepositoryException      if a database access error occurs
     */
    public Page<User> findFriendsOnPage(Integer userId, Pageable pageable) {
        if (userId == null) throw new IllegalArgumentException("User ID cannot be null");
        if (pageable == null) throw new IllegalArgumentException("Pageable cannot be null");

        List<User> friends = new ArrayList<>();
        String sqlData = """
        SELECT u.id, u.username, u.first_name, u.last_name
        FROM friendships f
        JOIN users u ON (u.id = f.id_user1 OR u.id = f.id_user2)
        WHERE (f.id_user1 = ? OR f.id_user2 = ?) AND u.id != ?
        ORDER BY u.id
        LIMIT ? OFFSET ?
        """;
        String sqlCount = "SELECT COUNT(*) AS count FROM friendships WHERE id_user1 = ? OR id_user2 = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement pageStmt = connection.prepareStatement(sqlData);
             PreparedStatement countStmt = connection.prepareStatement(sqlCount)) {

            pageStmt.setInt(1, userId);
            pageStmt.setInt(2, userId);
            pageStmt.setInt(3, userId);
            pageStmt.setInt(4, pageable.getPageSize());
            pageStmt.setInt(5, pageable.getPageNumber() * pageable.getPageSize());

            try (ResultSet rs = pageStmt.executeQuery()) {
                while (rs.next()) {
                    User friend = new User(
                            rs.getString("username"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                    friend.setId(rs.getInt("id"));
                    friends.add(friend);
                }
            }

            countStmt.setInt(1, userId);
            countStmt.setInt(2, userId);
            int totalCount = 0;
            try (ResultSet rsCount = countStmt.executeQuery()) {
                if (rsCount.next()) {
                    totalCount = rsCount.getInt("count");
                }
            }

            return new Page<>(friends, totalCount);
        } catch (SQLException e) {
            throw new RepositoryException("Error while paging friendships.", e);
        }
    }
}