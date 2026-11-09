package service;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;
import repository.RepositoryException;

import java.util.ArrayList;
import java.util.List;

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
        for (Friendship f : friendshipRepository.findAll()) {
            User u1 = userRepository.findOne(f.getIdUser1());
            User u2 = userRepository.findOne(f.getIdUser2());
            if (u1 != null && u2 != null) {
                u1.addFriend(u2);
                u2.addFriend(u1);
            }
        }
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
        User u = userRepository.findOne(username);
        if(u != null) {
            List<Integer> friends = new ArrayList<>();
            for(Friendship f : friendshipRepository.findAll()) {
                if(f.getIdUser1().equals(username) ||  f.getIdUser2().equals(username)) {
                    friends.add(f.getId());
                }
            }

            for(Integer f : friends) {
                removeFriendshipById(f);
            }

            return userRepository.delete(username);
        } else {
            throw new ServiceException("User not found!");
        }
    }

    /**
     * Removes a friendship by its unique identifier and detaches bidirectional references.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(Integer id){
        Friendship friendship = friendshipRepository.findOne(id);
        if(friendship != null){
            User u1 = userRepository.findOne(friendship.getIdUser1());
            User u2 = userRepository.findOne(friendship.getIdUser2());

            if(u1 !=  null && u2 != null) {
                u1.removeFriend(u2);
                u2.removeFriend(u1);
            }
            friendshipRepository.delete(id);
        }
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
        int groups = 0;

        for(User user : userRepository.findAll()) {
            if(!visited.contains(user.getId())) {
                groups++;
                dfs(user, visited);
            }
        }
        return groups;
    }

    /**
     * Recursively traverses reachable nodes using DFS to mark all connected users in a community.
     *
     * @param user    the current node being visited
     * @param visited the list tracking visited user identifiers
     */
    private void dfs(User user, List<String> visited) {
        visited.add(user.getId());
        for(User f : user.getFriends()) {
            if(!visited.contains(f.getId())) {
                dfs(f, visited);
            }
        }
    }

    /**
     * Identifies the most active community, defined as the connected component
     * containing the longest simple path.
     *
     * @return a List containing the usernames of the members in the most active community
     */
    public List<String> getMostActiveGroup(){
        List<String> visited = new ArrayList<>();
        List<String> group = new ArrayList<>();
        int maxPath = 0;
        for(User user : userRepository.findAll()) {
            if(!visited.contains(user.getId())) {
                List<String> curentGroup = new ArrayList<>();
                dfsForGroup(user, visited, curentGroup);

                int length = getMaxLength(curentGroup);

                if(length > maxPath) {
                    maxPath = length;
                    group = curentGroup;
                }
            }
        }
        return group;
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
        for(User f : user.getFriends()) {
            if(!visited.contains(f.getId())) {
                dfsForGroup(f, visited, currentGroup);
            }
        }
    }

    /**
     * Calculează cel mai lung drum simplu dintr-o anumită comunitate.
     * Lansăm un DFS de căutare a drumului maxim din fiecare nod al comunității.
     */
    private int getMaxLength(List<String> curentGroup) {
        int max = 0;
        for(String i : curentGroup) {
            User startNode = userRepository.findOne(i);
            List<String> visited = new ArrayList<>();
            int pathLength = dfsForLenght(startNode, visited);
            if(pathLength > max) {
                max = pathLength;
            }
        }
        return max;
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
        int max = 0;
        for(User f : startNode.getFriends()) {
            if(!visited.contains(f.getId())) {
                int depth = dfsForLenght(f, visited);
                if(depth > max) {
                    max = depth;
                }
            }
        }
        visited.remove(startNode.getId());
        return max + 1;
    }
}
