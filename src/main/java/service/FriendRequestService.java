package service;

import domain.FriendRequest;
import domain.FriendRequestId;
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

public class FriendRequestService implements Observable<FriendRequest> {
    private final Repository<Integer, User> userRepository;
    private final List<FriendRequest> requests = new ArrayList<>();
    private final ObservableSupport<FriendRequest> observable = new ObservableSupport<>();

    public FriendRequestService(Repository<Integer, User> userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository cannot be null");
    }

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
            FriendRequest request = new FriendRequest(senderId, receiverId);
            if (findRequest(request.getId()) != null) {
                throw new ServiceException("A friend request already exists between these users");
            }
            requests.add(request);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, request));
            return request;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    public FriendRequest updateRequestStatus(FriendRequestId id, FriendRequest.Status status) {
        Objects.requireNonNull(id, "Friend request ID cannot be null");
        Objects.requireNonNull(status, "Request status cannot be null");
        FriendRequest request = findRequest(id);
        if (request == null) {
            throw new ServiceException("Friend request not found");
        }
        request.setStatus(status);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, request));
        return request;
    }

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

    public List<FriendRequest> getAllRequests() {
        return List.copyOf(requests);
    }

    private FriendRequest findRequest(FriendRequestId id) {
        return requests.stream()
                .filter(request -> request.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void requireUser(Integer userId) {
        if (userRepository.findOne(userId) == null) {
            throw new ServiceException("User with ID " + userId + " does not exist");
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
