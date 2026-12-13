package service;

import domain.*;
import domain.reports.*;
import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Provides data aggregation operations for social-network reports.
 * Uses the configured repositories to calculate activity, rankings,
 * suggestions, and aggregate statistics.
 */
public class ReportService {

    private final Repository<Integer, User> userRepository;
    private final Repository<FriendshipId, Friendship> friendshipRepository;
    private final Repository<FriendRequestId, FriendRequest> requestRepository;


    /**
     * Creates a report service using the application repositories.
     *
     * @param userRepository repository used to look up users
     * @param friendshipRepository repository used to read friendships
     * @param requestRepository repository used to read friend requests
     */
    public ReportService(Repository<Integer, User> userRepository,
                         Repository<FriendshipId, Friendship> friendshipRepository,
                         Repository<FriendRequestId, FriendRequest> requestRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * Helper: builds an adjacency map (userId -> set of friend IDs) in a single pass using streams.
     */
    private Map<Integer, Set<Integer>> buildAdjacencyMap() {
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .flatMap(f -> Stream.of(
                        Map.entry(f.getIdUser1(), f.getIdUser2()),
                        Map.entry(f.getIdUser2(), f.getIdUser1())
                ))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())
                ));
    }

    private Map<Integer, User> getUsersMap() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    /**
     * R1: Chronological history of friendships created and friend requests sent/received
     * for a user within a given date range.
     *
     * @param userId identifier of the user whose activity is reported
     * @param fromDate inclusive start date
     * @param toDate inclusive end date
     * @return chronologically ordered friendship and friend-request activity
     * @throws IllegalArgumentException if an argument is null or the interval is invalid
     */
    public List<ActivityItem> getUserHistory(Integer userId, LocalDate fromDate, LocalDate toDate) {
        if (userId == null || fromDate == null || toDate == null) {
            throw new IllegalArgumentException("User and date interval must not be null!");
        }
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date!");
        }

        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.plusDays(1).atStartOfDay();
        Map<Integer, User> users = getUsersMap();

        Stream<ActivityItem> friendshipStream = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getIdUser1().equals(userId) || f.getIdUser2().equals(userId))
                .filter(f -> f.getDateFrom() != null && !f.getDateFrom().isBefore(start) && f.getDateFrom().isBefore(end))
                .map(f -> {
                    Integer otherId = f.getIdUser1().equals(userId) ? f.getIdUser2() : f.getIdUser1();
                    User other = users.get(otherId);
                    String name = other != null ? other.getUsername() : "User #" + otherId;
                    return new ActivityItem(f.getDateFrom(), "Friendship", "Friends with " + name, "ACTIVE");
                });

        Stream<ActivityItem> requestStream = StreamSupport.stream(requestRepository.findAll().spliterator(), false)
                .filter(r -> r.getSenderId().equals(userId) || r.getReceiverId().equals(userId))
                .filter(r -> r.getCreatedAt() != null && !r.getCreatedAt().isBefore(start) && r.getCreatedAt().isBefore(end))
                .map(r -> {
                    boolean isSent = r.getSenderId().equals(userId);
                    Integer otherId = isSent ? r.getReceiverId() : r.getSenderId();
                    User other = users.get(otherId);
                    String name = other != null ? other.getUsername() : "User #" + otherId;
                    String direction = isSent ? "Sent request to " + name : "Received request from " + name;
                    return new ActivityItem(r.getCreatedAt(), "Friend Request", direction, r.getStatus().name());
                });

        return Stream.concat(friendshipStream, requestStream)
                .sorted(Comparator.comparing(ActivityItem::date))
                .toList();
    }

    /**
     * R2: Top N users ordered descending by friend count, then ascending by full name.
     *
     * @param n maximum number of users to return
     * @return top users ordered by friend count and full name
     * @throws IllegalArgumentException if n is not positive
     */
    public List<UserStat> getTopNUsers(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("N must be greater than 0!");
        }
        Map<Integer, Set<Integer>> adjacency = buildAdjacencyMap();

        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(u -> new UserStat(u, adjacency.getOrDefault(u.getId(), Set.of()).size()))
                .sorted(Comparator.comparingLong(UserStat::friendCount).reversed()
                        .thenComparing(stat -> stat.user().getFirstname() + " " + stat.user().getLastname()))
                .limit(n)
                .toList();
    }

    /**
     * R3: Friend suggestions (friends of friends not yet friends with userId),
     * sorted descending by the number of mutual friends.
     *
     * @param userId identifier of the user receiving suggestions
     * @return friend suggestions ordered by mutual-friend count
     * @throws IllegalArgumentException if userId is null
     */
    public List<FriendSuggestion> getFriendSuggestions(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null!");
        }
        Map<Integer, Set<Integer>> adjacency = buildAdjacencyMap();
        Map<Integer, User> users = getUsersMap();
        Set<Integer> directFriends = adjacency.getOrDefault(userId, Set.of());

        return directFriends.stream()
                .flatMap(friendId -> adjacency.getOrDefault(friendId, Set.of()).stream())
                .filter(candidateId -> !candidateId.equals(userId) && !directFriends.contains(candidateId))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> users.containsKey(entry.getKey()))
                .map(entry -> new FriendSuggestion(users.get(entry.getKey()), entry.getValue()))
                .sorted(Comparator.comparingLong(FriendSuggestion::mutualFriendsCount).reversed()
                        .thenComparing(s -> s.suggestedUser().getUsername()))
                .toList();
    }

    /**
     * R4 (part 1): Total number of friend requests grouped by status.
     *
     * @return request counts ordered by status name
     */
    public List<RequestStatusStat> getRequestStatsByStatus() {
        return StreamSupport.stream(requestRepository.findAll().spliterator(), false)
                .collect(Collectors.groupingBy(r -> r.getStatus().name(), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new RequestStatusStat(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(RequestStatusStat::status))
                .toList();
    }

    /**
     * R4 (part 2): Number of new friendships grouped by year-month (YYYY-MM).
     *
     * @return monthly friendship counts ordered by month
     */
    public List<MonthlyFriendshipStat> getNewFriendshipsPerMonth() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getDateFrom() != null)
                .collect(Collectors.groupingBy(f -> f.getDateFrom().format(formatter), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new MonthlyFriendshipStat(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MonthlyFriendshipStat::month))
                .toList();
    }
}
