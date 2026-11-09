package domain;

import java.util.function.Predicate;

/**
 * Utility class offering reusable filter predicates for User entities.
 */
public final class UserCriteria {

    private UserCriteria() {
        // Private constructor to prevent instantiation
    }

    /**
     * Predicate checking if the user's first name contains a given substring (case-insensitive).
     */
    public static Predicate<User> byFirstName(String query) {
        return user -> user.getFirstname() != null &&
                user.getFirstname().toLowerCase().contains(query.toLowerCase());
    }

    /**
     * Predicate checking if the user's last name contains a given substring (case-insensitive).
     */
    public static Predicate<User> byLastName(String query) {
        return user -> user.getLastname() != null &&
                user.getLastname().toLowerCase().contains(query.toLowerCase());
    }

    /**
     * Predicate checking if the username starts with a given prefix.
     */
    public static Predicate<User> byUsernameStartsWith(String prefix) {
        return user -> user.getUsername() != null &&
                user.getUsername().startsWith(prefix);
    }

    /**
     * Method checking if the user has no friends.
     */
    public static boolean hasNoFriends(User user) {
        return user.getFriends().isEmpty();
    }
}
