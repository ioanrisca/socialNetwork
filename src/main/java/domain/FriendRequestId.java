package domain;

import java.io.Serializable;
import java.util.Objects;

public final class FriendRequestId implements Serializable {
    private final Integer senderId;
    private final Integer receiverId;

    public FriendRequestId(Integer senderId, Integer receiverId) {
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Friend request user IDs cannot be null");
        }
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("A user cannot send a friend request to themselves");
        }
        this.senderId = senderId;
        this.receiverId = receiverId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof FriendRequestId that)) return false;
        return senderId.equals(that.senderId) && receiverId.equals(that.receiverId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(senderId, receiverId);
    }
}
