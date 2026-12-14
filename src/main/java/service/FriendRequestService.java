package service;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.Friendship;
import domain.FriendshipId;
import domain.RequestStatus;
import domain.User;
import repository.InMemoryRepository;
import repository.Repository;
import repository.RepositoryException;
import util.observer.ChangeEventType;
import util.observer.EntityChangeEvent;
import util.observer.Observable;
import util.observer.ObservableSupport;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service handling the creation, response and deletion of friend requests.
 */
public class FriendRequestService implements Observable<FriendRequest> {
    private final Repository<Integer, User> userRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final Repository<FriendRequestId, FriendRequest> requestRepository;
    private final FriendshipService friendshipService;
    private final ObservableSupport<FriendRequest> observable = new ObservableSupport<>();

    /**
     * Creates a friend request service with only a user repository.
     *
     * @param userRepository repository used to validate users
     */
    public FriendRequestService(Repository<Integer, User> userRepository) {
        this(userRepository, null, null);
    }

    /**
     * Creates a fully configured friend request service.
     *
     * @param userRepository repository used to validate users
     * @param friendshipRepository repository used to manage accepted friendships
     * @param friendshipService service used to create accepted friendships
     */
    public FriendRequestService(Repository<Integer, User> userRepository,
                                Repository<FriendshipId, Friendship> friendshipRepository,
                                FriendshipService friendshipService) {
        this(userRepository, friendshipRepository, friendshipService,
                new InMemoryRepository<>(request -> { }));
    }

    /**
     * Creates a friend request service with an explicitly configured request repository.
     *
     * @param userRepository repository used to validate users
     * @param friendshipRepository repository used to manage accepted friendships
     * @param friendshipService service used to create accepted friendships
     * @param requestRepository repository used to persist friend requests and their statuses
     */
    public FriendRequestService(Repository<Integer, User> userRepository,
                                Repository<FriendshipId, Friendship> friendshipRepository,
                                FriendshipService friendshipService,
                                Repository<FriendRequestId, FriendRequest> requestRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository cannot be null");
        this.friendshipRepository = friendshipRepository;
        this.friendshipService = friendshipService;
        this.requestRepository = Objects.requireNonNull(requestRepository, "Friend request repository cannot be null");
    }

    /**
     * Sends a pending friend request, or resets a previously rejected request
     * from the same sender to the same recipient.
     * A pending request in either direction blocks the operation.
     *
     * @param senderId ID of the sending user
     * @param receiverId ID of the receiving user
     * @return the created request or the existing request reset for resending
     */
    public FriendRequest sendRequest(Integer senderId, Integer receiverId) {
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Sender and receiver IDs cannot be null");
        }
        if (senderId.equals(receiverId)) {
            throw new ServiceException("A user cannot send a friend request to themselves");
        }
        try {
            requireUser(senderId);
            requireUser(receiverId);
            if (friendshipRepository != null
                    && friendshipRepository.findOne(new FriendshipId(senderId, receiverId)) != null) {
                throw new ServiceException("These users are already friends");
            }
            FriendRequestId requestId = new FriendRequestId(senderId, receiverId);
            FriendRequest existingRequest = findRequest(requestId);
            FriendRequest reverseRequest = findRequest(new FriendRequestId(receiverId, senderId));
            boolean pendingRequestExists = (existingRequest != null
                    && existingRequest.getStatus() == RequestStatus.PENDING)
                    || (reverseRequest != null && reverseRequest.getStatus() == RequestStatus.PENDING);
            if (pendingRequestExists) {
                throw new ServiceException("A pending friend request already exists between these users");
            }
            if (existingRequest != null) {
                if (existingRequest.getStatus() != RequestStatus.REJECTED) {
                    throw new ServiceException("This friend request has already been answered");
                }
                LocalDateTime previousCreatedAt = existingRequest.getCreatedAt();
                RequestStatus previousStatus = existingRequest.getStatus();
                existingRequest.resetForResend();
                try {
                    if (requestRepository.update(existingRequest) != null) {
                        throw new ServiceException("Friend request could not be reset");
                    }
                } catch (RuntimeException exception) {
                    existingRequest.restoreState(previousCreatedAt, previousStatus);
                    if (exception instanceof ServiceException) {
                        throw exception;
                    }
                    throw new ServiceException("Friend request could not be reset", exception);
                }
                notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, existingRequest));
                return existingRequest;
            }
            FriendRequest request = new FriendRequest(senderId, receiverId);
            if (requestRepository.save(request) != null) {
                throw new ServiceException("A friend request already exists between these users");
            }
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, request));
            return request;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Finds and updates a pending request, creating a friendship if accepted.
     *
     * @param id request identifier
     * @param status response status
     * @return updated friend request
     */
    private FriendRequest updateRequestStatus(FriendRequestId id, RequestStatus status) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        Objects.requireNonNull(status, "Request status cannot be null");
        if (status == RequestStatus.PENDING) {
            throw new IllegalArgumentException("A response must be APPROVED or REJECTED");
        }
        FriendRequest request = findRequest(id);
        if (request == null) {
            throw new ServiceException("Friend request not found");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ServiceException("This friend request has already been answered");
        }
        Friendship createdFriendship = null;
        if (status == RequestStatus.APPROVED) {
            createdFriendship = createFriendship(request);
        }
        request.setStatus(status);
        try {
            if (requestRepository.update(request) != null) {
                throw new ServiceException("Friend request could not be updated");
            }
        } catch (RuntimeException exception) {
            request.setStatus(RequestStatus.PENDING);
            if (createdFriendship != null) {
                try {
                    friendshipRepository.delete(createdFriendship.getId());
                } catch (RuntimeException rollbackException) {
                    throw new ServiceException(
                            "Friend request update failed and friendship rollback failed",
                            rollbackException);
                }
            }
            if (exception instanceof ServiceException) {
                throw exception;
            }
            throw new ServiceException("Friend request could not be updated", exception);
        }
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, request));
        return request;
    }

    /**
     * Records the recipient's response to a friend request.
     *
     * @param id composite request identifier
     * @param responderId ID of the responding user
     * @param status accepted or rejected status
     * @return updated request
     */
    public FriendRequest respondToRequest(FriendRequestId id, Integer responderId, RequestStatus status) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        Objects.requireNonNull(responderId, "Responder ID cannot be null");
        if (!id.getReceiverId().equals(responderId)) {
            throw new ServiceException("Only the recipient can respond to a friend request");
        }
        return updateRequestStatus(id, status);
    }

    /**
     * Deletes a friend request regardless of its status.
     *
     * @param id composite request identifier
     * @return deleted request, or null if it did not exist
     */
    public FriendRequest deleteRequest(FriendRequestId id) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        FriendRequest request = findRequest(id);
        if (request == null) {
            return null;
        }
        requestRepository.delete(id);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, request));
        return request;
    }

    /**
     * Retrieves all current friend requests.
     *
     * @return immutable list of friend requests
     */
    public List<FriendRequest> getAllRequests() {
        return List.copyOf(allRequests());
    }

    private List<FriendRequest> allRequests() {
        try {
            List<FriendRequest> allRequests = new ArrayList<>();
            requestRepository.findAll().forEach(allRequests::add);
            return allRequests;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Looks up a request by its composite identifier.
     *
     * @param id request identifier
     * @return matching request, or null when it is not present
     */
    private FriendRequest findRequest(FriendRequestId id) {
        try {
            return requestRepository.findOne(id);
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Ensures that a user with the given ID exists.
     *
     * @param userId user identifier to check
     * @throws ServiceException if the user does not exist
     */
    private void requireUser(Integer userId) {
        if (userRepository.findOne(userId) == null) {
            throw new ServiceException("User with ID " + userId + " does not exist");
        }
    }

    /**
     * Creates the friendship represented by an accepted request if it is absent.
     *
     * @param request accepted request
     * @throws ServiceException if friendship persistence is not configured
     */
    private Friendship createFriendship(FriendRequest request) {
        if (friendshipRepository == null) {
            throw new ServiceException("Friendship repository is not configured");
        }
        FriendshipId id = new FriendshipId(request.getSenderId(), request.getReceiverId());
        if (friendshipRepository.findOne(id) == null) {
            if (friendshipService != null) {
                return friendshipService.addFriendshipByIds(request.getSenderId(), request.getReceiverId());
            } else {
                Friendship friendship = new Friendship(request.getSenderId(), request.getReceiverId());
                friendshipRepository.save(friendship);
                return friendship;
            }
        }
        return null;
    }

    @Override
    public void addObserver(util.observer.Observer<FriendRequest> observer) {
        observable.addObserver(observer);
    }

    @Override
    public void removeObserver(util.observer.Observer<FriendRequest> observer) {
        observable.removeObserver(observer);
    }

    @Override
    public void notifyObservers(EntityChangeEvent<FriendRequest> event) {
        observable.notifyObservers(event);
    }
}
