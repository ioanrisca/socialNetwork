package repository;

import domain.Entity;
import domain.validators.Validator;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementare în memorie a interfeței Repository.
 * Datele sunt stocate într-un HashMap și se vor pierde la oprirea aplicației.
 *
 * @param <ID> tipul identificatorului
 * @param <E> tipul entității
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    protected final Validator<E> validator;
    protected Map<ID, E> entities;

    /**
     * Constructor care primește un validator prin Dependency Injection.
     * @param validator validatorul utilizat pentru verificarea entităților înainte de salvare/update
     */
    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
        this.entities = new HashMap<>();
    }

    @Override
    public E findById(ID id) {
        if(id == null){
            throw new RepositoryException("Id must not be null!");
        }
        return entities.get(id);
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public E save(E entity) {
        if (entity == null){
            throw new RepositoryException("Entity must not be null!");
        }
        validator.validate(entity);
        if(entities.containsKey(entity.getId()))
            return entities.get(entity.getId());
        entities.put(entity.getId(), entity);
        return null;
    }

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

    @Override
    public E delete(ID id) {
        if(id == null){
            throw new RepositoryException("Id must not be null!");
        }
        return entities.remove(id);
    }
}
