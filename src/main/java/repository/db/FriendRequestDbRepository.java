package repository.db;

import domain.FriendRequest;
import domain.RequestStatus;
import domain.validators.ValidationException;
import repository.Repository;
import repository.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FriendRequestDbRepository implements Repository<Long, FriendRequest> {
    private final String url;
    private final String username;
    private final String password;

    public FriendRequestDbRepository(String url, String username, String password) {
        this.url = Objects.requireNonNull(url, "Database URL cannot be null");
        this.username = Objects.requireNonNull(username, "Database username cannot be null");
        this.password = Objects.requireNonNull(password, "Database password cannot be null");
    }

    @Override
    public FriendRequest findOne(Long id) {
        if (id == null) throw new IllegalArgumentException("Request ID cannot be null");
        String sql = "SELECT id, from_id, to_id, status, date FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRequest(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Error while fetching friend request " + id, exception);
        }
    }

    @Override
    public Iterable<FriendRequest> findAll() {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT id, from_id, to_id, status, date FROM friend_requests ORDER BY id";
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

    @Override
    public FriendRequest save(FriendRequest entity) {
        if (entity == null) throw new IllegalArgumentException("Request cannot be null");
        validate(entity);
        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getFrom());
            statement.setInt(2, entity.getTo());
            statement.setString(3, entity.getStatus().name());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RepositoryException("The database did not return a friend request ID");
                }
                entity.setId(keys.getLong(1));
            }
            return null;
        } catch (SQLException exception) {
            if ("23505".equals(exception.getSQLState())) {
                throw new RepositoryException(
                        "A pending friend request already exists between these users", exception);
            }
            throw new RepositoryException("Error while saving friend request", exception);
        }
    }

    @Override
    public FriendRequest update(FriendRequest entity) {
        if (entity == null) throw new IllegalArgumentException("Request cannot be null");
        if (entity.getId() == null) throw new IllegalArgumentException("Request ID cannot be null");
        validate(entity);
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ? AND status = 'PENDING'";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getStatus().name());
            statement.setLong(2, entity.getId());
            return statement.executeUpdate() == 0 ? entity : null;
        } catch (SQLException exception) {
            throw new RepositoryException("Error while updating friend request " + entity.getId(), exception);
        }
    }

    @Override
    public FriendRequest delete(Long id) {
        if (id == null) throw new IllegalArgumentException("Request ID cannot be null");
        FriendRequest request = findOne(id);
        if (request == null) return null;
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 0 ? null : request;
        } catch (SQLException exception) {
            throw new RepositoryException("Error while deleting friend request " + id, exception);
        }
    }

    private FriendRequest mapRequest(ResultSet resultSet) throws SQLException {
        FriendRequest request = new FriendRequest(
                resultSet.getInt("from_id"),
                resultSet.getInt("to_id"),
                RequestStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("date").toLocalDateTime());
        request.setId(resultSet.getLong("id"));
        return request;
    }

    private void validate(FriendRequest request) {
        if (request.getFrom() == null || request.getTo() == null) {
            throw new ValidationException("Sender and recipient IDs cannot be null");
        }
        if (request.getFrom().equals(request.getTo())) {
            throw new ValidationException("A user cannot send a friend request to themselves");
        }
        Objects.requireNonNull(request.getStatus(), "Request status cannot be null");
        Objects.requireNonNull(request.getDate(), "Request date cannot be null");
    }
}
