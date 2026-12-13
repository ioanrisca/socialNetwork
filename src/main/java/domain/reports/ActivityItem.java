package domain.reports;

import java.time.LocalDateTime;

/**
 * Represents a chronological activity item (friendship or friend request) for a user.
 */
public record ActivityItem(LocalDateTime date, String type, String details, String status) {}
