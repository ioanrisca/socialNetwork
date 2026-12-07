package domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a friend request sent by one user to another.
 * The sender and receiver IDs form the request's unique identifier.
 */
public class FriendRequest extends Entity<FriendRequestId> {
    /** Date and time when the request was created. */
    private final LocalDateTime createdAt;
    /** Current response status of the request. */
    private Status status;

    /**
     * Creates a new pending friend request with the current creation date.
     *
     * @param senderId ID of the user sending the request
     * @param receiverId ID of the user receiving the request
     * @throws IllegalArgumentException if an ID is null or both IDs are equal
     */
    public FriendRequest(Integer senderId, Integer receiverId) {
        this(senderId, receiverId, LocalDateTime.now(), Status.PENDING);
    }

    /**
     * Creates a friend request with explicitly defined creation data and status.
     * This constructor is used when loading a request from persistence.
     *
     * @param senderId ID of the user sending the request
     * @param receiverId ID of the user receiving the request
     * @param createdAt date and time when the request was created
     * @param status current status of the request
     * @throws IllegalArgumentException if an ID is null or both IDs are equal
     * @throws NullPointerException if the creation date or status is null
     */
    public FriendRequest(Integer senderId, Integer receiverId,
                         LocalDateTime createdAt, Status status) {
        this.id = new FriendRequestId(senderId, receiverId);
        this.createdAt = Objects.requireNonNull(createdAt, "Request date cannot be null");
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
    }

    /**
     * Gets the ID of the user who sent the request.
     *
     * @return sender ID
     */
    public Integer getSenderId() {
        return id.getSenderId();
    }

    /**
     * Gets the ID of the user who received the request.
     *
     * @return receiver ID
     */
    public Integer getReceiverId() {
        return id.getReceiverId();
    }

    /**
     * Gets the date and time when the request was created.
     *
     * @return creation date
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Gets the current status of the friend request.
     *
     * @return request status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Updates the current status of the friend request.
     *
     * @param status new request status
     * @throws NullPointerException if status is null
     */
    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
    }

    /**
     * Possible states of a friend request.
     */
    public enum Status {
        /** The request is waiting for a response. */
        PENDING,
        /** The receiver accepted the request. */
        ACCEPTED,
        /** The receiver rejected the request. */
        REJECTED
    }
}
