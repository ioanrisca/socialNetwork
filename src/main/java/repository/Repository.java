package repository;

import domain.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * CRUD repository interface for managing entities.
 *
 * @param <ID> the type of the entity's identifier
 * @param <E>  the type of entity managed by this repository, extending Entity
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * Finds and returns an entity by its unique identifier.
     *
     * @param id the identifier of the entity to find; must not be null
     * @return the found entity, or null if no entity exists with the specified id
     * @throws IllegalArgumentException if the provided id is null
     */
    E findOne(ID id);

    /**
     * Retrieves all entities stored in the repository.
     *
     * @return an Iterable collection containing all persisted entities
     */
    Iterable<E> findAll();

    /**
     * Saves a new entity to the repository.
     *
     * @param entity the entity to be saved; must not be null
     * @return null if the entity was successfully saved, or the existing entity if an entity with this ID is already present
     * @throws IllegalArgumentException if the provided entity is null
     * @throws domain.validators.ValidationException if the entity fails domain validation rules
     */
    E save(E entity);

    /**
     * Updates an existing entity in the repository.
     *
     * @param entity the entity containing updated data; must not be null
     * @return null if the entity was updated successfully, or the entity itself if no entity with this ID exists
     * @throws IllegalArgumentException if the provided entity is null
     * @throws domain.validators.ValidationException if the updated entity fails domain validation rules
     */
    E update(E entity);

    /**
     * Removes an entity from the repository by its unique identifier.
     *
     * @param id the identifier of the entity to delete; must not be null
     * @return the removed entity, or null if no entity with the given ID existed
     * @throws IllegalArgumentException if the provided id is null
     */
    E delete(ID id);

    /**
     * Filters and returns all entities matching the specified predicate.
     *
     * @param filter the predicate used to evaluate entities; must not be null
     * @return a List of entities that satisfy the predicate
     * @throws NullPointerException if the filter is null
     */
    default List<E> findAll(Predicate<E> filter) {
        if (filter == null) {
            throw new IllegalArgumentException("Filter cannot be null!");
        }
        List<E> result = new ArrayList<>();
        for (E entity : findAll()) {
            if (filter.test(entity)) {
                result.add(entity);
            }
        }
        return result;
    }
}
