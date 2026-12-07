package domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class FriendRequest extends Entity<Long> {
    private final Integer from;
    private final Integer to;
    private RequestStatus status;
    private final LocalDateTime date;

    public FriendRequest(Integer from, Integer to) {
        this(from, to, RequestStatus.PENDING, LocalDateTime.now());
    }

    public FriendRequest(Integer from, Integer to, RequestStatus status, LocalDateTime date) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Sender and recipient IDs cannot be null");
        }
        this.from = from;
        this.to = to;
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
        this.date = Objects.requireNonNull(date, "Request date cannot be null");
    }

    public Integer getFrom() {
        return from;
    }

    public Integer getTo() {
        return to;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = Objects.requireNonNull(status, "Request status cannot be null");
    }

    public LocalDateTime getDate() {
        return date;
    }
}
