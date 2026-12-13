package domain.reports;

/**
 * Represents the count of new friendships created in a specific month (e.g., "2026-12").
 */
public record MonthlyFriendshipStat(String month, long count) {}
