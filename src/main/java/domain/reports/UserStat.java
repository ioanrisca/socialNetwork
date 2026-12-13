package domain.reports;

import domain.User;

/**
 * Represents a user paired with their total number of friends.
 */
public record UserStat(User user, long friendCount) {}