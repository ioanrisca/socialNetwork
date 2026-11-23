package repository;

import domain.Entity;
import util.Page;
import util.Pageable;
import util.Sort;

/**
 * Generic repository interface extending {@link Repository} to support pagination and sorting capabilities.
 *
 * @param <ID> the type of the entity identifier
 * @param <E>  the type of entity managed by this repository, extending {@link Entity}
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Retrieves a paginated slice of entities.
     *
     * @param pageable the pagination parameters specifying the page index and size; must not be null
     * @return a {@link Page} containing the entities on the requested page and the total element count
     * @throws IllegalArgumentException if {@code pageable} is null
     * @throws RepositoryException      if an error occurs while accessing the underlying storage
     */
    Page<E> findAllOnPage(Pageable pageable);

    /**
     * Retrieves a paginated and sorted slice of entities.
     *
     * @param pageable the pagination parameters specifying the page index and size; must not be null
     * @param sort     the sorting criteria specifying the field and sort direction; must not be null
     * @return a {@link Page} containing the requested slice of sorted entities and the total element count
     * @throws IllegalArgumentException if {@code pageable} or {@code sort} is null
     * @throws RepositoryException      if an error occurs while accessing the underlying storage
     */
    Page<E> findAllOnPage(Pageable pageable, Sort sort);
}
