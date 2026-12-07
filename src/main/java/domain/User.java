package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user within the social network.
 * Extends the abstract Entity class using an Integer as its identifier.
 */
public class User extends Entity<Integer> {

    /**
     * The username of the user
     */
    private String username;

    /**
     * The first name of the user.
     */
    private String firstname;

    /**
     * The last name of the user.
     */
    private String lastname;

    /**
     * The list of friends associated with this user.
     */
    private List<User> friends;

    /**
     * Constructs a new User with the specified username, first name, and last name.
     *
     *
     * @param username  the unique username (now a regular field, not the ID)
     * @param firstname the first name of the user
     * @param lastname  the last name of the user
     */
    public User(String username, String firstname, String lastname) {
        this.username = username;
        this.firstname = firstname;
        this.lastname = lastname;
        this.friends = new ArrayList<>();
    }

    /**
     * Gets the username of the user.
     *
     * @return the unique username
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Sets the username of the user.
     *
     * @param username the new username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the first name of the user.
     *
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }

    /**
     * Sets the first name of the user.
     *
     * @param firstname the new first name to set
     */
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    /**
     * Gets the last name of the user.
     *
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }

    /**
     * Sets the last name of the user.
     *
     * @param lastname the new last name to set
     */
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    /**
     * Returns the list of friends of the user.
     *
     * @return a List containing User objects
     */
    public List<User> getFriends() {
        return friends;
    }

    /**
     * Adds a friend to the user's friend list.
     *
     * @param friend the User entity to be added as a friend
     */
    public void addFriend(User friend) {
        this.friends.add(friend);
    }

    /**
     * Removes a friend from the user's friend list.
     *
     * @param friend the User entity to be removed from the friend list
     * @return true if the friend was found and removed, false otherwise
     */
    public boolean removeFriend(User friend) {
        return this.friends.remove(friend);
    }

    /**
     * Returns a string representation of the user entity.
     *
     * @return a string containing the username, first name, and last name
     */
    @Override
    public String toString() {
        return "Utilizator{" +
                "username: " + username +
                "| firstname: " + firstname +
                "| lastname: " + lastname + "}";
    }
}