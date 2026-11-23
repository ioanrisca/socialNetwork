package service;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import repository.FriendshipRepository;
import repository.PagingRepository;
import repository.Repository;
import repository.RepositoryException;
import util.Page;
import util.Pageable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;

/**
 * Service class that handles business logic and interactions regarding Friendship relationships.
 */
public class FriendshipService {
    private final Repository<Integer, User> userRepository;
    private final Repository<Integer, Friendship> friendshipRepository;
    private final int pageSize;

    /**
     * Constructs a FriendshipService with the specified user and friendship repositories.
     *
     * @param userRepository       the repository handling User persistence
     * @param friendshipRepository the repository handling Friendship persistence
     * @param pageSize             the default number of elements per page
     */
    public FriendshipService(Repository<Integer, User> userRepository, Repository<Integer, Friendship> friendshipRepository,  int pageSize) {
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
            friendship.setId(getNewFriendshipId());
            friendshipRepository.save(friendship);
        } catch (RepositoryException | IllegalArgumentException | ValidationException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    /**
     * Deletes a friendship by its unique identifier.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(Integer id){
        try {
            friendshipRepository.delete(id);
        } catch (RepositoryException | IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), e);
        }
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
        Integer idToRemove = null;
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
     * Computes the next available unique integer ID for a new Friendship entity.
     *
     * @return the auto-incremented integer ID
     */
    private Integer getNewFriendshipId() {
        int max = 0;
        for (Friendship friendship : friendshipRepository.findAll()) {
            if(friendship.getId() != null && friendship.getId() > max) {
                max = friendship.getId();
            }
        }
        return max + 1;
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
            if (friendshipRepository instanceof PagingRepository<Integer, Friendship> pagingRepo) {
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
     * @throws IllegalArgumentException if pageNumber < 0 or pageSize <= 0
     * @throws ServiceException         if the user does not exist or a repository error occurs
     */
    public Page<User> getFriendsOnPage(String username, int pageNumber) {
        return getFriendsOnPage(username, new Pageable(pageNumber, pageSize));
    }
}
