package repository;

import domain.User;
import util.Page;
import util.Pageable;
import util.Sort;

/**
 * Repository interface for managing persistence operations on {@link User} entities.
 * Extends {@link PagingRepository} to support basic CRUD operations alongside
 * paginated and optionally sorted queries.
 */
public interface UserRepository extends PagingRepository<Integer, User>{

    /**
     * Retrieves a page of users sorted according to the provided sorting criteria.
     *
     * @param pageable the pagination parameters specifying the page index and size; must not be null
     * @param sort     the sorting criteria specifying the field and order; must not be null
     * @return a {@link Page} containing the requested slice of sorted users and the total count
     * @throws IllegalArgumentException if {@code pageable} or {@code sort} is null
     * @throws RepositoryException      if an underlying storage or database access error occurs
     */
    Page<User> findAllOnPage(Pageable pageable, Sort sort);
}
