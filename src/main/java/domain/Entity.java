package domain;

import java.io.Serializable;
import java.util.Objects;

/**
 * Base class for all entities in the application.
 *
 * @param <ID> the type of the entity's identifier
 */
public abstract class Entity<ID> implements Serializable {

    /**
     * The unique identifier of the entity.
     */
    protected ID id;

    /**
     * Gets the identifier of the entity.
     *
     * @return the identifier of type ID
     */
    public ID getId() {
        return id;
    }

    /**
     * Sets the identifier of the entity.
     *
     * @param id the new identifier to be set
     */
    public void setId(ID id) {
        this.id = id;
    }

    /**
     * Compares this entity to the specified object.
     * Two entities are considered equal if they have the same identifier.
     *
     * @param obj the object to compare this entity against
     * @return true if the given object is an Entity with the same id, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true; }
        if (!(obj instanceof Entity<?> entity)) { return false; }
        return Objects.equals(id, entity.id);
    }

    /**
     * Returns a hash code value for the entity based on its identifier.
     *
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a string representation of the entity.
     *
     * @return a string representation containing the entity's id
     */
    @Override
    public String toString() {
        return "Entity: {id=" + id + "}";
    }
}