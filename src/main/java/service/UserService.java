package service;

import domain.Friendship;
import domain.User;
import repository.Repository;

import java.util.ArrayList;
import java.util.List;

public class UserService {
    private final Repository<Integer, User> userRepository;
    private final Repository<Integer, Friendship> friendshipRepository;

    /**
     * Constructor cu Dependency Injection pentru repository-uri.
     * @param userRepository repository-ul pentru utilizatori
     * @param friendshipRepository repository-ul pentru prietenii
     */
    public UserService(Repository<Integer, User> userRepository, Repository<Integer, Friendship> friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    /**
     * Adaugă un utilizator nou în rețea.
     * @param username numele de utilizator
     * @param firstName prenumele utilizatorului
     * @param lastName numele utilizatorului
     */
    public void addUser(String username, String firstName, String lastName) {
        User user = new User(username, firstName, lastName);
        user.setId(getNewUserId());
        userRepository.save(user);
    }

    /**
     * Șterge un utilizator și toate prieteniile asociate lui.
     * @param userID ID-ul utilizatorului de șters
     * @return utilizatorul șters sau null dacă nu a fost găsit
     */
    public User removeUser(Integer userID) {
        User u = userRepository.findById(userID);
        if(u != null) {
            List<Integer> friends = new ArrayList<>();
            for(Friendship f : friendshipRepository.findAll()) {
                if(f.getIdUser1().equals(userID) ||  f.getIdUser2().equals(userID)) {
                    friends.add(f.getId());
                }
            }

            for(Integer f : friends) {
                removeFriendshipById(f);
            }

            return userRepository.delete(userID);
        } else {
            throw new ServiceException("User not found!");
        }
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

    public Iterable<User> getAllUsers(){
        return userRepository.findAll();
    }

    private Integer getNewUserId() {
        int max = 0;
        for (User user : userRepository.findAll()) {
            if(user.getId() > max) {
                max = user.getId();
            }
        }
        return max + 1;
    }

    /**
     * Determină numărul de comunități (componente conexe) din rețea.
     * Folosește algoritmul DFS (Depth-First Search) pentru a parcurge graful.
     *
     * @return numărul de componente conexe
     */
    public int getNumberOfGroups(){
        List<Integer> visited = new ArrayList<>();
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
     * Metodă recursivă privată pentru parcurgerea în adâncime (DFS).
     * Marchează toate nodurile (utilizatorii) accesibile dintr-un nod sursă.
     */
    private void dfs(User user, List<Integer> visited) {
        visited.add(user.getId());
        for(User f : user.getFriends()) {
            if(!visited.contains(f.getId())) {
                dfs(f, visited);
            }
        }
    }

    /**
     * Determină cea mai sociabilă comunitate (componenta conexă cu cel mai lung drum).
     *
     * @return o listă conținând ID-urile utilizatorilor din cea mai sociabilă comunitate
     */
    public List<Integer> getMostActiveGroup(){
        List<Integer> visited = new ArrayList<>();
        List<Integer> group = new ArrayList<>();
        int maxPath = 0;
        for(User user : userRepository.findAll()) {
            if(!visited.contains(user.getId())) {
                List<Integer> curentGroup = new ArrayList<>();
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
     * DFS adaptat pentru a aduna toți membrii unei comunități într-o listă.
     */
    private void dfsForGroup(User user, List<Integer> visited, List<Integer> curentGroup) {
        visited.add(user.getId());
        curentGroup.add(user.getId());
        for(User f : user.getFriends()) {
            if(!visited.contains(f.getId())) {
                dfsForGroup(f, visited, curentGroup);
            }
        }
    }

    /**
     * Calculează cel mai lung drum simplu dintr-o anumită comunitate.
     * Lansăm un DFS de căutare a drumului maxim din fiecare nod al comunității.
     */
    private int getMaxLength(List<Integer> curentGroup) {
        int max = 0;
        for(Integer i : curentGroup) {
            User startNode = userRepository.findById(i);
            List<Integer> visited = new ArrayList<>();
            int pathLength = dfsForLenght(startNode, visited);
            if(pathLength > max) {
                max = pathLength;
            }
        }
        return max;
    }

    /**
     * Parcurgere recursivă Backtracking/DFS pentru a găsi adâncimea maximă (drumul cel mai lung).
     */
    private int dfsForLenght(User startNode, List<Integer> visited) {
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
