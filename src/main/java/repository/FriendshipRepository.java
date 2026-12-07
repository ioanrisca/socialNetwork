package repository;

import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import util.Page;
import util.Pageable;

/**
 * Repository interface for managing persistence operations on {@link Friendship} entities.
 * Extends {@link PagingRepository} to provide CRUD operations and pagination for friendships,
 * along with dedicated queries for retrieving paginated friend lists for specific users.
 */
public interface FriendshipRepository extends PagingRepository<FriendshipId, Friendship>{

    /**
     * Retrieves a paginated slice of friends for a specified user identifier.
     *
     * @param id       the unique identifier of the user whose friends are retrieved; must not be null
     * @param pageable the pagination parameters specifying the page index and size; must not be null
     * @return a {@link Page} containing the {@link User} entities representing friends on the requested page and the total friend count
     * @throws IllegalArgumentException if {@code id} or {@code pageable} is null
     * @throws RepositoryException      if an underlying storage or database access error occurs
     */
    Page<User> findFriendsOnPage(Integer id, Pageable pageable);
}
