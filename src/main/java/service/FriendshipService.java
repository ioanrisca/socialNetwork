package service;

import domain.Friendship;
import domain.User;
import repository.Repository;
import repository.RepositoryException;

import java.util.stream.StreamSupport;

/**
 * Service class that handles business logic and interactions regarding Friendship relationships.
 */
public class FriendshipService {
    private final Repository<Integer, User> userRepository;
    private final Repository<Integer, Friendship> friendshipRepository;

    /**
     * Constructs a FriendshipService with the specified user and friendship repositories.
     *
     * @param userRepository       the repository handling User persistence
     * @param friendshipRepository the repository handling Friendship persistence
     */
    public FriendshipService(Repository<Integer, User> userRepository, Repository<Integer, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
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

        User user1 = StreamSupport.stream(userRepository.findAll().spliterator(),false)
                .filter(u->u.getUsername().equals(username1))
                .findFirst().orElseThrow(() -> new  ServiceException("User with this username does not exists!"));

        User user2 = StreamSupport.stream(userRepository.findAll().spliterator(),false)
                .filter(u->u.getUsername().equals(username2))
                .findFirst().orElseThrow(() -> new  ServiceException("User with this username does not exists!"));

        Friendship friendship = new Friendship(user1.getId(), user2.getId());
        for(Friendship f : friendshipRepository.findAll()) {
            if(f.getIdUser1().equals(friendship.getIdUser1()) && f.getIdUser2().equals(friendship.getIdUser2())) {
                throw new ServiceException("Friendship already exists!");
            }
        }
        friendship.setId(getNewFriendshipId());
        friendshipRepository.save(friendship);

        user1.addFriend(user2);
        user2.addFriend(user1);
    }

    /**
     * Deletes a friendship by its unique identifier and updates in-memory bidirectional references.
     *
     * @param id the unique identifier of the friendship to delete
     */
    private void removeFriendshipById(Integer id){
        try {
            Friendship friendship = friendshipRepository.findOne(id);
            if (friendship != null) {
                User u1 = userRepository.findOne(friendship.getIdUser1());
                User u2 = userRepository.findOne(friendship.getIdUser2());

                if (u1 != null && u2 != null) {
                    u1.removeFriend(u2);
                    u2.removeFriend(u1);
                }
                friendshipRepository.delete(id);
            }
        } catch (RepositoryException e) {
            throw new ServiceException(e.getMessage());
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

}
