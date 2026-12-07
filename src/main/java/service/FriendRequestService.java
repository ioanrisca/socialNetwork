package service;

import domain.Friendship;
import domain.FriendshipId;
import domain.FriendRequest;
import domain.RequestStatus;
import domain.User;
import repository.Repository;
import repository.RepositoryException;
import util.observer.ChangeEventType;
import util.observer.EntityChangeEvent;
import util.observer.Observable;
import util.observer.ObservableSupport;

import java.util.Objects;
import java.util.stream.StreamSupport;

public class FriendRequestService extends ObservableSupport<FriendRequest>
        implements Observable<FriendRequest> {
    private final Repository<Integer, User> userRepository;
    private final Repository<Long, FriendRequest> requestRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final FriendshipService friendshipService;

    public FriendRequestService(Repository<Integer, User> userRepository,
                                  Repository<Long, FriendRequest> requestRepository,
                                  Repository<FriendshipId, Friendship> friendshipRepository) {
        this(userRepository, requestRepository, friendshipRepository, null);
    }

    public FriendRequestService(Repository<Integer, User> userRepository,
                                  Repository<Long, FriendRequest> requestRepository,
                                  Repository<FriendshipId, Friendship> friendshipRepository,
                                  FriendshipService friendshipService) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository cannot be null");
        this.requestRepository = Objects.requireNonNull(requestRepository, "Request repository cannot be null");
        this.friendshipRepository = Objects.requireNonNull(friendshipRepository, "Friendship repository cannot be null");
        this.friendshipService = friendshipService;
    }

    public FriendRequest sendRequest(Integer fromId, Integer toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Sender and recipient IDs cannot be null");
        }
        if (fromId.equals(toId)) {
            throw new ServiceException("You cannot send a friend request to yourself");
        }
        try {
            requireUser(fromId);
            requireUser(toId);
            if (friendshipRepository.findOne(new FriendshipId(fromId, toId)) != null) {
                throw new ServiceException("These users are already friends");
            }
            boolean pendingRequestExists = StreamSupport.stream(requestRepository.findAll().spliterator(), false)
                    .anyMatch(request -> request.getStatus() == RequestStatus.PENDING
                            && ((request.getFrom().equals(fromId) && request.getTo().equals(toId))
                            || (request.getFrom().equals(toId) && request.getTo().equals(fromId))));
            if (pendingRequestExists) {
                throw new ServiceException("A pending friend request already exists between these users");
            }

            FriendRequest request = new FriendRequest(fromId, toId);
            requestRepository.save(request);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, request));
            return request;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    public FriendRequest respond(Long requestId, Integer responderId, RequestStatus response) {
        if (requestId == null || responderId == null || response == null) {
            throw new IllegalArgumentException("Request ID, responder ID, and response are required");
        }
        if (response == RequestStatus.PENDING) {
            throw new IllegalArgumentException("A response must be APPROVED or REJECTED");
        }
        try {
            FriendRequest request = requestRepository.findOne(requestId);
            if (request == null) {
                throw new ServiceException("Friend request not found");
            }
            if (!request.getTo().equals(responderId)) {
                throw new ServiceException("Only the recipient can respond to a friend request");
            }
            if (request.getStatus() != RequestStatus.PENDING) {
                throw new ServiceException("This friend request has already been answered");
            }

            if (response == RequestStatus.APPROVED) {
                saveFriendshipIfMissing(request);
            }

            request.setStatus(response);
            if (requestRepository.update(request) != null) {
                throw new ServiceException("This friend request has already been answered");
            }
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, request));
            return request;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    public Iterable<FriendRequest> getAllRequests() {
        try {
            return requestRepository.findAll();
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    private void saveFriendshipIfMissing(FriendRequest request) {
        FriendshipId friendshipId = new FriendshipId(request.getFrom(), request.getTo());
        if (friendshipRepository.findOne(friendshipId) == null) {
            if (friendshipService == null) {
                friendshipRepository.save(new Friendship(request.getFrom(), request.getTo()));
            } else {
                friendshipService.addFriendshipByIds(request.getFrom(), request.getTo());
            }
        }
    }

    private void requireUser(Integer userId) {
        if (userRepository.findOne(userId) == null) {
            throw new ServiceException("User with ID " + userId + " does not exist");
        }
    }
}
