package service;

import domain.Friendship;
import domain.User;
import domain.UserCriteria;
import domain.validators.ValidationException;
import repository.Repository;
import repository.RepositoryException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Service class responsible for handling business logic regarding User entities
 * and graph analysis of community networks.
 */
public class UserService {
    private final Repository<String, User> userRepository;
    private final Repository<Integer, Friendship> friendshipRepository;

    /**
     * Constructs a new UserService with the required repositories.
     *
     * @param userRepository       the repository for managing User entities
     * @param friendshipRepository the repository for managing Friendship entities
     */
    public UserService(Repository<String, User> userRepository, Repository<Integer, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        syncFriendships();
    }

    /**
     * Reconstructs bidirectional object references in memory
     * based on persisted friendships.
     */
    private void syncFriendships() {
        List <Integer> invalidFriendships = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                        .filter(f -> userRepository.findOne(f.getIdUser1()) == null ||
                                userRepository.findOne(f.getIdUser2()) == null)
                                .map(Friendship::getId)  //instanta a unui obiect oarecare
                                        .toList();
        invalidFriendships.forEach(invalidFriendship -> {
            System.out.println("Friendship with id: " + invalidFriendship + " has one or both users nonexistent!");
            friendshipRepository.delete(invalidFriendship);
        });

        StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .forEach(f->{
                    Optional<User> optU1 = Optional.ofNullable(userRepository.findOne(f.getIdUser1()));
                    Optional<User> optU2 = Optional.ofNullable(userRepository.findOne(f.getIdUser2()));

                    optU1.ifPresent(u1->optU2.ifPresent(u2 -> {
                        u1.addFriend(u2);
                        u2.addFriend(u1);
                    }));
                });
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
            if(userRepository.save(user) != null ){
                throw new ServiceException("User with this username already exists!");
            }

        } catch (RepositoryException | ValidationException e){
            throw new ServiceException(e.getMessage());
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
        User u = Optional.ofNullable(userRepository.findOne(username))
                .orElseThrow(() -> new ServiceException("User not found!"));
            List<Integer> friendships = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                    .filter(f -> f.getIdUser1().equals(username) || f.getIdUser2().equals(username))
                    .map(Friendship::getId)
                    .toList();

            friendships.forEach(this::removeFriendshipById);  //instanta a unui obiect anume
            return userRepository.delete(username);
    }

    /**
     * Removes a friendship by its unique identifier and detaches bidirectional references.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(Integer id){
        Optional.ofNullable(friendshipRepository.findOne(id))
                .ifPresent(friendship -> {
                    Optional<User> optU1 = Optional.ofNullable(userRepository.findOne(friendship.getIdUser1()));
                    Optional<User> optU2 = Optional.ofNullable(userRepository.findOne(friendship.getIdUser2()));
                    optU1.ifPresent(u1 -> optU2.ifPresent(u2 -> {
                        u1.removeFriend(u2);
                        u2.removeFriend(u1);
                    }));
                });
            friendshipRepository.delete(id);
        }

    /**
     * Retrieves all users currently registered in the network.
     *
     * @return an Iterable collection of all User entities
     */
    public Iterable<User> getAllUsers(){
        return userRepository.findAll();
    }

    /**
     * Determines the total number of connected communities (connected components)
     * across the social network using Depth-First Search (DFS).
     *
     * @return the number of connected components
     */
    public int getNumberOfGroups(){
        List<String> visited = new ArrayList<>();

        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(user -> !visited.contains(user.getId()))
                .mapToInt(user -> {
                    dfs(user, visited);
                    return 1;
                }).sum();
    }

    /**
     * Recursively traverses reachable nodes using DFS to mark all connected users in a community.
     *
     * @param user    the current node being visited
     * @param visited the list tracking visited user identifiers
     */
    private void dfs(User user, List<String> visited) {
        visited.add(user.getId());

        user.getFriends().stream().filter(f -> !visited.contains(f.getId()))
                .forEach(f -> {dfs(f, visited);});
    }

    /**
     * Identifies the most active community, defined as the connected component
     * containing the longest simple path.
     *
     * @return a List containing the usernames of the members in the most active community
     */
    public List<String> getMostActiveGroup(){
        List<String> visited = new ArrayList<>();

        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(user -> !visited.contains(user.getId()))
                .map(user -> {
                    List<String> curentGroup = new ArrayList<>();
                    dfsForGroup(user, visited, curentGroup);
                    return curentGroup;
                }).max(Comparator.comparingInt(this::getMaxLength))
                .orElse(new ArrayList<>());
    }

    /**
     * Performs DFS to collect all members of a single connected component.
     *
     * @param user         the current user node
     * @param visited      the list of globally visited nodes
     * @param currentGroup the list accumulating all members of the current component
     */
    private void dfsForGroup(User user, List<String> visited, List<String> currentGroup) {
        visited.add(user.getId());
        currentGroup.add(user.getId());

        user.getFriends().stream()
                .filter(u -> !visited.contains(u.getId()))
                .forEach(u -> {dfsForGroup(u, visited, currentGroup);});
    }

    /**
     * Calculează cel mai lung drum simplu dintr-o anumită comunitate.
     * Lansăm un DFS de căutare a drumului maxim din fiecare nod al comunității.
     */
    private int getMaxLength(List<String> curentGroup) {
        return curentGroup.stream().map(userRepository::findOne)
                .mapToInt(startNode -> dfsForLenght(startNode, new ArrayList<>()))
                .max().orElse(0);
    }

    /**
     * Backtracking recursive search to calculate the maximum simple path depth starting from a node.
     *
     * @param startNode the current node in the path
     * @param visited   the path stack tracking visited nodes to avoid cycles
     * @return the maximum depth reachable from this node
     */
    private int dfsForLenght(User startNode, List<String> visited) {
        visited.add(startNode.getId());

        int max =  startNode.getFriends().stream()
                .filter(user -> !visited.contains(user.getId()))
                .mapToInt(user -> dfsForLenght(user, visited))
                .max().orElse(0);

        visited.remove(startNode.getId());
        return max + 1;
    }

    /**
     * Retrieves a list of all users sorted alphabetically by their last name.
     *
     * @return a sorted List of User entities
     */
    public List<User> getAllUsersSorted(Comparator<User> filter) {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .sorted(filter)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a list of users who currently have no friends.
     * Demonstrates the use of a static method reference.
     *
     * @return a List of User entities with an empty friend list
     */
    public List<User> getLonelyUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(UserCriteria::hasNoFriends)   //referința la metoda statică
                .toList();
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
}
