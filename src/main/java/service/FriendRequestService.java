package service;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import repository.Repository;
import repository.RepositoryException;
import util.observer.ChangeEventType;
import util.observer.EntityChangeEvent;
import util.observer.Observable;
import util.observer.ObservableSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service handling the creation, response and deletion of friend requests.
 */
public class FriendRequestService implements Observable<FriendRequest> {
    private final Repository<Integer, User> userRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final FriendshipService friendshipService;
    private final List<FriendRequest> requests = new ArrayList<>();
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
        this.userRepository = Objects.requireNonNull(userRepository, "User repository cannot be null");
        this.friendshipRepository = friendshipRepository;
        this.friendshipService = friendshipService;
    }

    /**
     * Sends a new pending friend request.
     *
     * @param senderId ID of the sending user
     * @param receiverId ID of the receiving user
     * @return newly created friend request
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
            boolean pendingRequestExists = requests.stream()
                    .anyMatch(request -> request.getStatus() == FriendRequest.Status.PENDING
                            && ((request.getSenderId().equals(senderId) && request.getReceiverId().equals(receiverId))
                            || (request.getSenderId().equals(receiverId) && request.getReceiverId().equals(senderId))));
            if (pendingRequestExists) {
                throw new ServiceException("A pending friend request already exists between these users");
            }
            FriendRequest request = new FriendRequest(senderId, receiverId);
            requests.add(request);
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
    private FriendRequest updateRequestStatus(FriendRequestId id, FriendRequest.Status status) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        Objects.requireNonNull(status, "Request status cannot be null");
        if (status == FriendRequest.Status.PENDING) {
            throw new IllegalArgumentException("A response must be ACCEPTED or REJECTED");
        }
        FriendRequest request = findRequest(id);
        if (request == null) {
            throw new ServiceException("Friend request not found");
        }
        if (request.getStatus() != FriendRequest.Status.PENDING) {
            throw new ServiceException("This friend request has already been answered");
        }
        if (status == FriendRequest.Status.ACCEPTED) {
            createFriendship(request);
        }
        request.setStatus(status);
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
    public FriendRequest respondToRequest(FriendRequestId id, Integer responderId, FriendRequest.Status status) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        Objects.requireNonNull(responderId, "Responder ID cannot be null");
        if (!id.getReceiverId().equals(responderId)) {
            throw new ServiceException("Only the recipient can respond to a friend request");
        }
        return updateRequestStatus(id, status);
    }

    /**
     * Deletes a friend request.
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
        requests.remove(request);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, request));
        return request;
    }

    /**
     * Retrieves all current friend requests.
     *
     * @return immutable list of friend requests
     */
    public List<FriendRequest> getAllRequests() {
        return List.copyOf(requests);
    }

    /**
     * Looks up a request by its composite identifier.
     *
     * @param id request identifier
     * @return matching request, or null when it is not present
     */
    private FriendRequest findRequest(FriendRequestId id) {
        return requests.stream()
                .filter(request -> request.getId().equals(id))
                .findFirst()
                .orElse(null);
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
    private void createFriendship(FriendRequest request) {
        if (friendshipRepository == null) {
            throw new ServiceException("Friendship repository is not configured");
        }
        FriendshipId id = new FriendshipId(request.getSenderId(), request.getReceiverId());
        if (friendshipRepository.findOne(id) == null) {
            if (friendshipService != null) {
                friendshipService.addFriendshipByIds(request.getSenderId(), request.getReceiverId());
            } else {
                friendshipRepository.save(new Friendship(request.getSenderId(), request.getReceiverId()));
            }
        }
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
