package domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class FriendRequest extends Entity<FriendRequestId> {
    private final LocalDateTime createdAt;
    private Status status;

    public FriendRequest(Integer senderId, Integer receiverId) {
        this(senderId, receiverId, LocalDateTime.now(), Status.PENDING);
    }

    public FriendRequest(Integer senderId, Integer receiverId,
                         LocalDateTime createdAt, Status status) {
        this.id = new FriendRequestId(senderId, receiverId);
        this.createdAt = Objects.requireNonNull(createdAt, "Request date cannot be null");
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
    }

    public Integer getSenderId() {
        return id.getSenderId();
    }

    public Integer getReceiverId() {
        return id.getReceiverId();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
    }

    public enum Status {
        PENDING,
        ACCEPTED,
        REJECTED
    }
}
