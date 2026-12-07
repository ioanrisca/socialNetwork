package domain;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable identifier of a friend request, composed of the sender and receiver IDs.
 */
public final class FriendRequestId implements Serializable {
    /** ID of the user who sent the request. */
    private final Integer senderId;
    /** ID of the user who received the request. */
    private final Integer receiverId;

    /**
     * Creates an identifier for a friend request.
     *
     * @param senderId ID of the sender
     * @param receiverId ID of the receiver
     * @throws IllegalArgumentException if either ID is null or the IDs are equal
     */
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

    /**
     * Gets the sender ID.
     *
     * @return sender ID
     */
    public Integer getSenderId() {
        return senderId;
    }

    /**
     * Gets the receiver ID.
     *
     * @return receiver ID
     */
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
