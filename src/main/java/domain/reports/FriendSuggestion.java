package domain.reports;

import domain.User;

/**
 * Represents a friend suggestion along with the number of mutual friends.
 */
public record FriendSuggestion(User suggestedUser, long mutualFriendsCount) {}
