package domain.reports;

/**
 * Represents the count of friend requests grouped by status.
 */
public record RequestStatusStat(String status, long count) {}