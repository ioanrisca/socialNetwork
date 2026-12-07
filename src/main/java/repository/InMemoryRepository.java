package repository;

import domain.Entity;
import domain.User;
import domain.validators.ValidationException;
import domain.validators.Validator;

import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of the Repository interface.
 * Stores entities in a HashMap, meaning data is transient and will be lost once the application terminates.
 *
 * @param <ID> the type of the entity's identifier
 * @param <E>  the type of entity managed by the repository, extending Entity
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    /** Validator applied before entities are stored or updated. */
    protected final Validator<E> validator;
    /** Entities stored by their identifiers. */
    protected Map<ID, E> entities;

    /**
     * Constructs an InMemoryRepository with the provided validator.
     *
     * @param validator the entity validator to be used
     */
    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
        this.entities = new HashMap<>();
    }

    /**
     * Finds an entity by its unique identifier.
     *
     * @param id the identifier of the entity to retrieve; must not be null
     * @return the entity matching the given identifier, or null if no such entity exists
     * @throws RepositoryException if the given identifier is null
     */
    @Override
    public E findOne(ID id) {
        if(id == null){
            throw new RepositoryException("Id must not be null!");
        }
        return entities.get(id);
    }

    /**
     * Retrieves all entities stored in the repository.
     *
     * @return an Iterable collection of all current entities
     */
    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    /**
     * Validates and stores a new entity in memory.
     *
     * @param entity the entity to be persisted; must not be null
     * @return null if the entity was stored successfully, or the existing entity if an entity with this ID is already present
     * @throws RepositoryException if the provided entity is null
     * @throws ValidationException if the entity fails domain validation rules
     */
    @Override
    public E save(E entity) {
        if (entity == null){
            throw new RepositoryException("Entity must not be null!");
        }

        if (entity.getId() == null) {
            if (entity instanceof User) {
                int nextId = entities.keySet().stream()
                        .filter(key -> key instanceof Integer)
                        .map(key -> (Integer) key)
                        .max(Integer::compareTo)
                        .orElse(0) + 1;
                entity.setId((ID) Integer.valueOf(nextId));
            } else {
                throw new RepositoryException("Entity ID must not be null!");
            }
        }

        if (entity instanceof User user) {
            boolean usernameExists = entities.values().stream()
                    .filter(existing -> existing instanceof User)
                    .map(existing -> (User) existing)
                    .anyMatch(existing -> existing.getUsername() != null
                            && existing.getUsername().equals(user.getUsername()));
            if (usernameExists) {
                throw new RepositoryException("Un utilizator cu acest username exista deja!");
            }
        }

        validator.validate(entity);
        if(entities.containsKey(entity.getId()))
            return entities.get(entity.getId());
        entities.put(entity.getId(), entity);
        return null;
    }

    /**
     * Validates and updates an existing entity in memory.
     *
     * @param entity the entity containing updated data; must not be null
     * @return null if the entity was updated successfully, or the provided entity if it does not exist
     * @throws RepositoryException if the provided entity is null
     * @throws ValidationException if the updated entity fails domain validation rules
     */
    @Override
    public E update(E entity) {
        if(entity == null){
            throw new RepositoryException("Entity must not be null!");
        }
        validator.validate(entity);
        if(entities.containsKey(entity.getId())){
            entities.put(entity.getId(), entity);
            return null;
        }
        return entity;
    }

    /**
     * Removes an entity from memory by its identifier.
     *
     * @param id the identifier of the entity to remove; must not be null
     * @return the removed entity, or null if no entity with the given identifier was present
     * @throws RepositoryException if the provided identifier is null
     */
    @Override
    public E delete(ID id) {
        if(id == null){
            throw new RepositoryException("Id must not be null!");
        }
        return entities.remove(id);
    }
}
