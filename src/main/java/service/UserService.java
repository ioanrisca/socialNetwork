package service;

import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import domain.UserCriteria;
import domain.validators.ValidationException;
import repository.PagingRepository;
import repository.Repository;
import repository.RepositoryException;
import util.Page;
import util.Pageable;
import util.observer.ChangeEventType;
import util.observer.EntityChangeEvent;
import util.observer.Observable;
import util.observer.ObservableSupport;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Service class responsible for handling business logic regarding User entities
 * and graph analysis of community networks.
 */
public class UserService extends ObservableSupport<User> implements Observable<User> {
    private final Repository<Integer, User> userRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final int pageSize;
    private FriendshipService friendshipService;

    /**
     * Constructs a new UserService with the required repositories.
     *
     * @param userRepository       the repository for managing User entities
     * @param friendshipRepository the repository for managing Friendship entities
     * @param pageSize             the default number of elements per page
     */
    public UserService(Repository<Integer, User> userRepository, Repository<FriendshipId, Friendship> friendshipRepository, int pageSize) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.pageSize = pageSize;
    }

    /**
     * Sets the friendship service used by user operations.
     *
     * @param friendshipService friendship service
     */
    public void setFriendshipService(FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    /**
     * Adds a new user to the social network.
     *
     * @param username  the unique identifier/username of the user
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     * @throws ServiceException if a user with the same username already exists,
     *                          or if validation fails
     */
    public void addUser(String username, String firstName, String lastName) {
        User user = new User(username, firstName, lastName);
        try{
            boolean usernameExists = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .anyMatch(existingUser -> existingUser.getUsername() != null
                            && existingUser.getUsername().equals(username));
            if (usernameExists) {
                throw new ServiceException("User with this username already exists!");
            }

            if(userRepository.save(user) != null ){
                throw new ServiceException("User with this username already exists!");
            }
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, user));

        } catch (RepositoryException | ValidationException | IllegalArgumentException e){
            throw new ServiceException(e.getMessage());
        }

    }

    /**
     * Updates an existing user's profile.
     *
     * @param id user ID
     * @param username new username
     * @param firstName new first name
     * @param lastName new last name
     */
    public void updateUser(Integer id, String username, String firstName, String lastName) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        User user = new User(username, firstName, lastName);
        user.setId(id);
        try {
            User existing = userRepository.findOne(id);
            if (existing == null) {
                throw new ServiceException("User not found");
            }
            boolean usernameTaken = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .anyMatch(other -> !other.getId().equals(id)
                            && Objects.equals(other.getUsername(), username));
            if (usernameTaken) {
                throw new ServiceException("User with this username already exists!");
            }
            userRepository.update(user);
            notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, user));
        } catch (RepositoryException | ValidationException | IllegalArgumentException exception) {
            throw new ServiceException(exception.getMessage(), exception);
        }
    }

    /**
     * Removes a user and all of their associated friendships from the network.
     *
     * @param username the username of the user to be removed
     * @return the deleted User entity
     * @throws ServiceException if no user with the specified username is found
     */
    public User removeUser(String username) {
        try {
            User user = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst().orElseThrow(() -> new ServiceException("User with this username does not exists!"));
            List<FriendshipId> friendships = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                    .filter(f -> f.getIdUser1().equals(user.getId()) || f.getIdUser2().equals(user.getId()))
                    .map(Friendship::getId)
                    .toList();

            friendships.forEach(this::removeFriendshipById);
            User deletedUser = userRepository.delete(user.getId());
            if (deletedUser != null) {
                notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, deletedUser));
            }
            return deletedUser;
        } catch (RepositoryException | ValidationException | IllegalArgumentException e){
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Removes a friendship by its unique identifier.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(FriendshipId id){
            if (friendshipService != null) {
                friendshipService.deleteFriendship(id);
                return;
            }
            friendshipRepository.delete(id);
        }

    /**
     * Retrieves all users currently registered in the network.
     *
     * @return an Iterable collection of all User entities
     */
    public Iterable<User> getAllUsers(){
        try {
            return userRepository.findAll();
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Builds an adjacency list representation of the social network graph
     * directly from the user and friendship repositories.
     *
     * @return a map from each user ID to the list of their friends' IDs
     */
    private Map<Integer, List<Integer>> buildAdjacencyMap() {
        Map<Integer, List<Integer>> adj = new HashMap<>();
        for (User u : userRepository.findAll()) {
            adj.put(u.getId(), new ArrayList<>());
        }
        for (Friendship f : friendshipRepository.findAll()) {
            if (adj.containsKey(f.getIdUser1()) && adj.containsKey(f.getIdUser2())) {
                adj.get(f.getIdUser1()).add(f.getIdUser2());
                adj.get(f.getIdUser2()).add(f.getIdUser1());
            }
        }
        return adj;
    }

    /**
     * Determines the total number of connected communities (connected components)
     * across the social network using Depth-First Search (DFS).
     *
     * @return the number of connected components
     * @throws ServiceException if a repository error occurs
     */
    public int getNumberOfGroups(){
        try {
            Map<Integer, List<Integer>> adj = buildAdjacencyMap();
            Set<Integer> visited = new HashSet<>();
            int groups = 0;

            for (Integer userId : adj.keySet()) {
                if (!visited.contains(userId)) {
                    dfs(userId, adj, visited);
                    groups++;
                }
            }
            return groups;
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Recursively traverses reachable nodes using DFS to mark all connected users in a community.
     *
     * @param userId  the ID of the current user node being visited
     * @param adj     the adjacency map representing the social network graph
     * @param visited the set tracking visited user identifiers
     */
    private void dfs(Integer userId, Map<Integer, List<Integer>> adj, Set<Integer> visited) {
        visited.add(userId);
        for (Integer friendId : adj.getOrDefault(userId, List.of())) {
            if (!visited.contains(friendId)) {
                dfs(friendId, adj, visited);
            }
        }
    }

    /**
     /**
     * Identifies the most active community, defined as the connected component
     * containing the longest simple path.
     *
     * @return a List containing the IDs of the members in the most active community
     * @throws ServiceException if a repository error occurs
     */
    public List<Integer> getMostActiveGroup() {
        try {
            Map<Integer, List<Integer>> adj = buildAdjacencyMap();
            Set<Integer> visited = new HashSet<>();

            return adj.keySet().stream()
                    .filter(id -> !visited.contains(id))
                    .map(id -> {
                        List<Integer> currentGroup = new ArrayList<>();
                        dfsForGroup(id, adj, visited, currentGroup);
                        return currentGroup;
                    })
                    .max(Comparator.comparingInt(group -> getMaxLength(group, adj)))
                    .orElse(new ArrayList<>());
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Performs DFS to collect all member IDs belonging to a single connected component.
     *
     * @param userId       the ID of the current user node
     * @param adj          the adjacency map representing the social network graph
     * @param visited      the set of globally visited user IDs
     * @param currentGroup the list accumulating all member IDs of the current component
     */
    private void dfsForGroup(Integer userId, Map<Integer, List<Integer>> adj, Set<Integer> visited, List<Integer> currentGroup) {
        visited.add(userId);
        currentGroup.add(userId);
        for (Integer friendId : adj.getOrDefault(userId, List.of())) {
            if (!visited.contains(friendId)) {
                dfsForGroup(friendId, adj, visited, currentGroup);
            }
        }
    }

    /**
     * Calculates the longest simple path within a specific community by running
     * a backtracking DFS from each member node.
     *
     * @param currentGroup the list of user IDs in the community
     * @param adj          the adjacency map representing the social network graph
     * @return the length of the longest simple path in the community
     */
    private int getMaxLength(List<Integer> currentGroup, Map<Integer, List<Integer>> adj) {
        return currentGroup.stream()
                .mapToInt(startId -> dfsForLength(startId, adj, new HashSet<>()))
                .max()
                .orElse(0);
    }

    /**
     * Backtracking recursive search to calculate the maximum simple path depth starting from a node.
     *
     * @param currentId the ID of the current node in the path
     * @param adj       the adjacency map representing the social network graph
     * @param visited   the set tracking nodes on the current path to avoid cycles
     * @return the maximum path depth reachable from this node
     */
    private int dfsForLength(Integer currentId, Map<Integer, List<Integer>> adj, Set<Integer> visited) {
        visited.add(currentId);
        int max = adj.getOrDefault(currentId, List.of()).stream()
                .filter(friendId -> !visited.contains(friendId))
                .mapToInt(friendId -> dfsForLength(friendId, adj, visited))
                .max()
                .orElse(0);
        visited.remove(currentId);
        return max + 1;
    }

    /**
     * Retrieves a list of all users sorted alphabetically by their last name.
     *
     * @param filter comparator used to order users
     * @return a sorted List of User entities
     */
    public List<User> getAllUsersSorted(Comparator<User> filter) {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .sorted(filter)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a list of users who currently have no friends in the network.
     *
     * @return a List of {@link User} entities with no associated friendships
     * @throws ServiceException if a repository error occurs
     */
    public List<User> getLonelyUsers() {
        try {
            Map<Integer, List<Integer>> adj = buildAdjacencyMap();
            return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .filter(u -> adj.getOrDefault(u.getId(), List.of()).isEmpty())
                    .toList();
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Filters the users in the repository based on a specified condition.
     *
     * @param filter a Predicate defining the filtering logic/condition that users must satisfy
     * @return a List of User entities that match the given predicate
     */
    public List<User> filterUser(Predicate<User> filter) {
        return userRepository.findAll(filter);
    }

    /**
     * Retrieves a paginated list of users.
     * Delegates to SQL pagination if the repository supports {@link PagingRepository},
     * otherwise performs in-memory pagination.
     *
     * @param pageable the pagination parameters (page number and page size); must not be null
     * @return a {@link Page} containing the users on the requested page and the total user count
     * @throws IllegalArgumentException if pageable is null
     * @throws ServiceException         if a repository error occurs
     */
    public Page<User> getUsersOnPage(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null!");
        }
        try {
            if (userRepository instanceof PagingRepository<Integer, User> pagingRepo) {
                return pagingRepo.findAllOnPage(pageable);
            }

            List<User> allUsers = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                    .sorted(Comparator.comparing(User::getId))
                    .toList();

            int total = allUsers.size();
            int fromIndex = pageable.getPageNumber() * pageable.getPageSize();
            if (fromIndex >= total) {
                return new Page<>(List.of(), total);
            }
            int toIndex = Math.min(fromIndex + pageable.getPageSize(), total);
            return new Page<>(allUsers.subList(fromIndex, toIndex), total);
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Returns the configured page size for user pagination.
     *
     * @return the number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Retrieves a page of users using the configured default page size.
     *
     * @param pageNumber the zero-based page index; must be >= 0
     * @return a {@link Page} containing the users on the requested page and the total user count
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     * @throws ServiceException         if a repository error occurs
     */
    public Page<User> getUsersOnPage(int pageNumber) {
        return getUsersOnPage(new Pageable(pageNumber, pageSize));
    }
}
