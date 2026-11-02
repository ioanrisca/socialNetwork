package service;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import repository.Repository;

public class FriendshipService {
    private final Repository<String, User> userRepository;
    private final Repository<Integer, Friendship> friendshipRepository;

    /**
     * Constructor cu Dependency Injection pentru repository-uri.
     * @param userRepository repository-ul pentru utilizatori
     * @param friendshipRepository repository-ul pentru prietenii
     */
    public FriendshipService(Repository<String, User> userRepository, Repository<Integer, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    /**
     * Creează o relație de prietenie între doi utilizatori.
     * @param username1 usernameul primului utilizator
     * @param username2 usernameul celui de-al doilea utilizator
     */
    public void addFriendship(String username1, String username2) {
        User u1 = userRepository.findById(username1);
        User u2 = userRepository.findById(username2);

        if(u1 ==  null || u2 == null) {
            throw new ValidationException("Both users must exist!");
        }

        Friendship friendship = new Friendship(username1, username2);
        for(Friendship f : friendshipRepository.findAll()) {
            if(f.getIdUser1().equals(friendship.getIdUser1()) && f.getIdUser2().equals(friendship.getIdUser2())) {
                throw new ServiceException("Friendship already exists!");
            }
        }
        friendship.setId(getNewFriendshipId());
        friendshipRepository.save(friendship);

        u1.addFriend(u2);
        u2.addFriend(u1);
    }

    /**
     * Șterge o prietenie pe baza ID-ului ei direct.
     * @param id ID-ul prieteniei de șters
     */
    private void removeFriendshipById(Integer id){
        Friendship friendship = friendshipRepository.findById(id);
        if(friendship != null){
            User u1 = userRepository.findById(friendship.getIdUser1());
            User u2 = userRepository.findById(friendship.getIdUser2());

            if(u1 !=  null && u2 != null) {
                u1.removeFriend(u2);
                u2.removeFriend(u1);
            }
            friendshipRepository.delete(id);
        }
    }

    /**
     * Șterge o prietenie specificând ID-urile celor doi utilizatori.
     */
    public void removeFriendship(String username1, String username2) {
        String usr1, usr2;
        if(username1.compareTo(username2) < 0){
            usr1 = username1;
            usr2 = username2;
        }
        else{
            usr1 = username2;
            usr2 = username1;
        }
        Integer idToRemove = null;
        for(Friendship f : friendshipRepository.findAll()) {
            if(f.getIdUser1().equals(usr1) && f.getIdUser2().equals(usr2)) {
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

    public Iterable<Friendship> getAllFriendships(){
        return friendshipRepository.findAll();
    }

    private Integer getNewFriendshipId() {
        int max = 0;
        for (Friendship friendship : friendshipRepository.findAll()) {
            if(friendship.getId() > max) {
                max = friendship.getId();
            }
        }
        return max + 1;
    }

}
