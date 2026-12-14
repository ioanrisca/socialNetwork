package repository.db;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.RequestStatus;
import domain.validators.ValidationException;
import repository.Repository;
import repository.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PostgreSQL repository for persisting friend requests.
 * A request is identified by the pair of sender and receiver user IDs.
 */
public class FriendRequestDbRepository implements Repository<FriendRequestId, FriendRequest> {
    private final String url;
    private final String username;
    private final String password;

    /**
     * Creates a friend request database repository.
     *
     * @param url JDBC database URL
     * @param username database username
     * @param password database password
     * @throws NullPointerException if any connection parameter is null
     */
    public FriendRequestDbRepository(String url, String username, String password) {
        this.url = Objects.requireNonNull(url, "Database URL cannot be null");
        this.username = Objects.requireNonNull(username, "Database username cannot be null");
        this.password = Objects.requireNonNull(password, "Database password cannot be null");
    }

    /**
     * Finds a friend request by its sender and receiver ID pair.
     *
     * @param id composite identifier of the request
     * @return the matching request, or null if no request exists
     * @throws IllegalArgumentException if id is null
     * @throws repository.RepositoryException if the database operation fails
     */
    @Override
    public FriendRequest findOne(FriendRequestId id) {
        if (id == null) throw new IllegalArgumentException("Request ID cannot be null");
        String sql = "SELECT from_id, to_id, status, date FROM friend_requests WHERE from_id = ? AND to_id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id.getSenderId());
            statement.setInt(2, id.getReceiverId());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRequest(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Error while fetching friend request " + id, exception);
        }
    }

    /**
     * Retrieves all persisted friend requests ordered by creation date.
     *
     * @return an iterable containing all friend requests
     * @throws repository.RepositoryException if the database operation fails
     */
    @Override
    public Iterable<FriendRequest> findAll() {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT from_id, to_id, status, date FROM friend_requests ORDER BY date";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                requests.add(mapRequest(resultSet));
            }
            return requests;
        } catch (SQLException exception) {
            throw new RepositoryException("Error while reading friend requests", exception);
        }
    }

    /**
     * Persists a new friend request.
     *
     * @param entity friend request to save
     * @return null when the request is saved successfully
     * @throws IllegalArgumentException if entity is null
     * @throws domain.validators.ValidationException if entity data is invalid
     * @throws repository.RepositoryException if the database operation fails
     */
    @Override
    public FriendRequest save(FriendRequest entity) {
        if (entity == null) throw new IllegalArgumentException("Request cannot be null");
        validate(entity);
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entity.getSenderId());
            statement.setInt(2, entity.getReceiverId());
            statement.setString(3, databaseStatus(entity.getStatus()));
            statement.setTimestamp(4, Timestamp.valueOf(entity.getCreatedAt()));
            statement.executeUpdate();
            return null;
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new RepositoryException(
                        "A friend request already exists between these users", exception);
            }
            throw new RepositoryException("Error while saving friend request", exception);
        }
    }

    /**
     * Updates the response to a pending request or resets a rejected request for resending.
     *
     * @param entity request containing the new status and date
     * @return the entity if the expected prior status was not found, otherwise null
     * @throws IllegalArgumentException if entity is null
     * @throws domain.validators.ValidationException if entity data is invalid
     * @throws repository.RepositoryException if the database operation fails
     */
    @Override
    public FriendRequest update(FriendRequest entity) {
        if (entity == null) throw new IllegalArgumentException("Request cannot be null");
        validate(entity);
        String expectedStatus = entity.getStatus() == RequestStatus.PENDING
                ? databaseStatus(RequestStatus.REJECTED)
                : databaseStatus(RequestStatus.PENDING);
        String sql = "UPDATE friend_requests SET status = ?, date = ? "
                + "WHERE from_id = ? AND to_id = ? AND status = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, databaseStatus(entity.getStatus()));
            statement.setTimestamp(2, Timestamp.valueOf(entity.getCreatedAt()));
            statement.setInt(3, entity.getSenderId());
            statement.setInt(4, entity.getReceiverId());
            statement.setString(5, expectedStatus);
            return statement.executeUpdate() == 0 ? entity : null;
        } catch (SQLException exception) {
            throw new RepositoryException("Error while updating friend request " + entity.getId(), exception);
        }
    }

    /**
     * Deletes a friend request identified by its sender and receiver IDs.
     *
     * @param id composite identifier of the request
     * @return the deleted request, or null if no request existed
     * @throws IllegalArgumentException if id is null
     * @throws repository.RepositoryException if the database operation fails
     */
    @Override
    public FriendRequest delete(FriendRequestId id) {
        if (id == null) throw new IllegalArgumentException("Request ID cannot be null");
        FriendRequest request = findOne(id);
        if (request == null) return null;
        String sql = "DELETE FROM friend_requests WHERE from_id = ? AND to_id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id.getSenderId());
            statement.setInt(2, id.getReceiverId());
            return statement.executeUpdate() == 0 ? null : request;
        } catch (SQLException exception) {
            throw new RepositoryException("Error while deleting friend request " + id, exception);
        }
    }

    /**
     * Converts the current database row into a domain friend request.
     *
     * @param resultSet result row containing request data
     * @return mapped friend request
     * @throws SQLException if a column cannot be read
     */
    private FriendRequest mapRequest(ResultSet resultSet) throws SQLException {
        FriendRequest request = new FriendRequest(
                resultSet.getInt("from_id"),
                resultSet.getInt("to_id"),
                resultSet.getTimestamp("date").toLocalDateTime(),
                mapStatus(resultSet.getString("status")));
        return request;
    }

    /**
     * Converts a stored status value to the domain status, including the legacy
     * {@code APPROVED} value.
     *
     * @param status status value read from the database
     * @return corresponding domain status
     * @throws IllegalArgumentException if the value is not a recognized status
     */
    private RequestStatus mapStatus(String status) {
        if ("APPROVED".equalsIgnoreCase(status)) {
            return RequestStatus.APPROVED;
        }
        return RequestStatus.valueOf(status);
    }

    /**
     * Maps the domain status to the status vocabulary used by the database.
     *
     * @param status domain status
     * @return status value to store
     */
    private String databaseStatus(RequestStatus status) {
        return status == RequestStatus.APPROVED ? "APPROVED" : status.name();
    }

    /**
     * Checks required request values before database persistence.
     *
     * @param request request to validate
     * @throws ValidationException if sender and receiver IDs are invalid
     * @throws NullPointerException if status or creation date is null
     */
    private void validate(FriendRequest request) {
        if (request.getSenderId() == null || request.getReceiverId() == null) {
            throw new ValidationException("Sender and recipient IDs cannot be null");
        }
        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new ValidationException("A user cannot send a friend request to themselves");
        }
        Objects.requireNonNull(request.getStatus(), "Request status cannot be null");
        Objects.requireNonNull(request.getCreatedAt(), "Request date cannot be null");
    }
}
