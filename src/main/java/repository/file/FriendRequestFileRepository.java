package repository.file;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.RequestStatus;
import domain.validators.ValidationException;

import java.time.LocalDateTime;

/**
 * File-backed repository for friend requests.
 * Persists requests as one pipe-separated record per line.
 */
public class FriendRequestFileRepository extends AbstractFileRepository<FriendRequestId, FriendRequest> {

    /**
     * Creates a friend-request file repository.
     *
     * @param fileName path of the file used for persistence
     */
    public FriendRequestFileRepository(String fileName) {
        super(request -> {
            if (request == null) {
                throw new ValidationException("Friend request cannot be null");
            }
            if (request.getSenderId() == null || request.getReceiverId() == null
                    || request.getSenderId().equals(request.getReceiverId())) {
                throw new ValidationException("Invalid friend request participants");
            }
            if (request.getCreatedAt() == null || request.getStatus() == null) {
                throw new ValidationException("Friend request date and status cannot be null");
            }
        }, fileName);
    }

    @Override
    protected FriendRequest extractEntity(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid friend request record");
        }
        Integer senderId = Integer.valueOf(parts[0].trim());
        Integer receiverId = Integer.valueOf(parts[1].trim());
        RequestStatus status = RequestStatus.valueOf(parts[2].trim().toUpperCase());
        LocalDateTime createdAt = LocalDateTime.parse(parts[3].trim());
        return new FriendRequest(senderId, receiverId, createdAt, status);
    }

    @Override
    protected String createEntityAsString(FriendRequest request) {
        return request.getSenderId() + "|" + request.getReceiverId() + "|"
                + request.getStatus().name() + "|" + request.getCreatedAt();
    }

    @Override
    public FriendRequest save(FriendRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Friend request cannot be null");
        }
        return super.save(request);
    }

    @Override
    public FriendRequest update(FriendRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Friend request cannot be null");
        }
        return super.update(request);
    }

    @Override
    public FriendRequest delete(FriendRequestId id) {
        if (id == null) {
            throw new IllegalArgumentException("Friend request ID cannot be null");
        }
        return super.delete(id);
    }
}
