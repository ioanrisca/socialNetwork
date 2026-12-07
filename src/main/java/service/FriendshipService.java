package service;

import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import domain.validators.ValidationException;
import repository.FriendshipRepository;
import repository.PagingRepository;
import repository.Repository;
import repository.RepositoryException;
import util.Page;
import util.Pageable;
import util.observer.ChangeEventType;
import util.observer.EntityChangeEvent;
import util.observer.Observable;
import util.observer.ObservableSupport;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;

/**
 * Service class that handles business logic and interactions regarding Friendship relationships.
 */
public class FriendshipService extends ObservableSupport<Friendship> implements Observable<Friendship> {
    private final Repository<Integer, User> userRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final int pageSize;

    /**
     * Constructs a FriendshipService with the specified user and friendship repositories.
     *
     * @param userRepository       the repository handling User persistence
     * @param friendshipRepository the repository handling Friendship persistence
     * @param pageSize             the default number of elements per page
     */
    public FriendshipService(Repository<Integer, User> userRepository, Repository<FriendshipId, Friendship> friendshipRepository,  int pageSize) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.pageSize = pageSize;
    }

    /**
     * Creates and persists a new friendship between two users.
     *
     * @param username1 the username of the first user
     * @param username2 the username of the second user
     * @throws ServiceException if either user does not exist
     * @throws ServiceException    if the friendship between these users already exists
     */
    public void addFriendship(String username1, String username2) {
        try {
            User user1 = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .filter(u -> u.getUsername().equals(username1))
                    .findFirst().orElseThrow(() -> new ServiceException("User with this username does not exists!"));

            User user2 = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .filter(u -> u.getUsername().equals(username2))
                    .findFirst().orElseThrow(() -> new ServiceException("User with this username does not exists!"));

            Friendship friendship = new Friendship(user1.getId(), user2.getId());
            for (Friendship f : friendshipRepository.findAll()) {
                if (f.getIdUser1().equals(friendship.getIdUser1()) && f.getIdUser2().equals(friendship.getIdUser2())) {
                    throw new ServiceException("Friendship already exists!");
                }
            }
            friendshipRepository.save(friendship);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, friendship));
        } catch (RepositoryException | IllegalArgumentException | ValidationException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    /**
     * Creates a friendship directly from user IDs.
     *
     * @param user1Id first user ID
     * @param user2Id second user ID
     * @return created friendship
     */
    public Friendship addFriendshipByIds(Integer user1Id, Integer user2Id) {
        if (user1Id == null || user2Id == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        try {
            if (userRepository.findOne(user1Id) == null || userRepository.findOne(user2Id) == null) {
                throw new ServiceException("Both users must exist before creating a friendship");
            }
            Friendship friendship = new Friendship(user1Id, user2Id);
            if (friendshipRepository.findOne(friendship.getId()) != null) {
                throw new ServiceException("Friendship already exists!");
            }
            friendshipRepository.save(friendship);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, friendship));
            return friendship;
        } catch (RepositoryException | IllegalArgumentException | ValidationException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Checks whether two users are already friends.
     *
     * @param user1Id first user ID
     * @param user2Id second user ID
     * @return true if the friendship exists
     */
    public boolean areFriends(Integer user1Id, Integer user2Id) {
        if (user1Id == null || user2Id == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        try {
            return friendshipRepository.findOne(new FriendshipId(user1Id, user2Id)) != null;
        } catch (RepositoryException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Deletes a friendship by its unique identifier.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(FriendshipId id){
        try {
            deleteFriendship(id);
        } catch (RepositoryException | IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    /**
     * Deletes a friendship by its composite identifier.
     *
     * @param id friendship identifier
     * @return deleted friendship, or null if it did not exist
     */
    public Friendship deleteFriendship(FriendshipId id) {
        if (id == null) {
            throw new IllegalArgumentException("Friendship ID cannot be null");
        }
        Friendship deleted = friendshipRepository.delete(id);
        if (deleted != null) {
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, deleted));
        }
        return deleted;
    }

    /**
     * Removes an existing friendship given the usernames of both participants.
     *
     * @param username1 the username of one user in the friendship
     * @param username2 the username of the other user in the friendship
     * @throws ServiceException if no active friendship is found between the given users
     */
    public void removeFriendship(String username1, String username2) {

        User user1 = StreamSupport.stream(userRepository.findAll().spliterator(),false)
                .filter(u->u.getUsername().equals(username1))
                .findFirst().orElseThrow(() -> new  ServiceException("User with this username does not exists!"));

        User user2 = StreamSupport.stream(userRepository.findAll().spliterator(),false)
                .filter(u->u.getUsername().equals(username2))
                .findFirst().orElseThrow(() -> new  ServiceException("User with this username does not exists!"));

        Friendship dummy = new Friendship(user1.getId(), user2.getId());
        FriendshipId idToRemove = null;
        for(Friendship f : friendshipRepository.findAll()) {
            if(f.getIdUser1().equals(dummy.getIdUser1()) && f.getIdUser2().equals(dummy.getIdUser2())) {
                idToRemove = f.getId();
                break;
            }
        }
        if(idToRemove != null) {
            removeFriendshipById(idToRemove);
        } else {
            throw  new ServiceException("Friendship not found!");
        }
    }

    /**
     * Updates the persisted data of an existing friendship.
     *
     * @param friendship friendship to update
     */
    public void updateFriendship(Friendship friendship) {
        if (friendship == null) {
            throw new IllegalArgumentException("Friendship cannot be null");
        }
        try {
            Friendship existing = friendshipRepository.findOne(friendship.getId());
            if (existing == null) {
                throw new ServiceException("Friendship not found!");
            }
            friendshipRepository.update(friendship);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, friendship));
        } catch (RepositoryException | IllegalArgumentException | ValidationException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Retrieves all active friendships in the network.
     *
     * @return an Iterable collection of all Friendship entities
     */
    public Iterable<Friendship> getAllFriendships(){
        try {
            return friendshipRepository.findAll();
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Retrieves a paginated list of friends for a specific user identified by username.
     * Uses SQL-level pagination when backed by {@link FriendshipRepository},
     * otherwise falls back to in-memory pagination.
     *
     * @param username the username of the user whose friends are retrieved
     * @param pageable the pagination parameters (page number and page size); must not be null
     * @return a {@link Page} containing the user's friends on the requested page and the total friend count
     * @throws IllegalArgumentException if pageable is null
     * @throws ServiceException         if the user does not exist or a repository error occurs
     */
    public Page<User> getFriendsOnPage(String username, Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null!");
        }
        try {
            User user = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst()
                    .orElseThrow(() -> new ServiceException("User with username '" + username + "' does not exist!"));

            if (friendshipRepository instanceof FriendshipRepository fRepo) {
                return fRepo.findFriendsOnPage(user.getId(), pageable);
            }

            List<User> allFriends = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                    .filter(f -> f.getIdUser1().equals(user.getId()) || f.getIdUser2().equals(user.getId()))
                    .map(f -> f.getIdUser1().equals(user.getId()) ? f.getIdUser2() : f.getIdUser1())
                    .map(userRepository::findOne)
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(User::getId))
                    .toList();

            int total = allFriends.size();
            int fromIndex = pageable.getPageNumber() * pageable.getPageSize();
            if (fromIndex >= total) {
                return new Page<>(List.of(), total);
            }
            int toIndex = Math.min(fromIndex + pageable.getPageSize(), total);
            return new Page<>(allFriends.subList(fromIndex, toIndex), total);
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Retrieves a paginated list of all friendships in the network.
     * Uses SQL-level pagination when backed by {@link PagingRepository},
     * otherwise falls back to in-memory pagination.
     *
     * @param pageable the pagination parameters (page number and page size); must not be null
     * @return a {@link Page} containing the friendships on the requested page and the total count
     * @throws IllegalArgumentException if pageable is null
     * @throws ServiceException         if a repository error occurs
     */
    public Page<Friendship> getFriendshipsOnPage(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null!");
        }
        try {
            if (friendshipRepository instanceof PagingRepository<FriendshipId, Friendship> pagingRepo) {
                return pagingRepo.findAllOnPage(pageable);
            }

            // Fallback pentru file / memory repository
            List<Friendship> allFriendships = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                    .sorted(Comparator.comparing(Friendship::getId))
                    .toList();

            int total = allFriendships.size();
            int fromIndex = pageable.getPageNumber() * pageable.getPageSize();
            if (fromIndex >= total) {
                return new Page<>(List.of(), total);
            }
            int toIndex = Math.min(fromIndex + pageable.getPageSize(), total);
            return new Page<>(allFriendships.subList(fromIndex, toIndex), total);
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Returns the configured page size for friendship pagination.
     *
     * @return the number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Retrieves a page of friends for the specified user using the configured default page size.
     *
     * @param username   the username of the user whose friends are retrieved
     * @param pageNumber the zero-based page index; must be >= 0
     * @return a {@link Page} containing the user's friends on the requested page and the total friend count
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     * @throws ServiceException         if the user does not exist or a repository error occurs
     */
    public Page<User> getFriendsOnPage(String username, int pageNumber) {
        return getFriendsOnPage(username, new Pageable(pageNumber, pageSize));
    }
}
