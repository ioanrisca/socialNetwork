package util.observer;

import java.util.Objects;

/**
 * Describes an entity change notification sent to observers.
 *
 * @param <E> type of changed entity
 */
public final class EntityChangeEvent<E> {
    private final ChangeEventType type;
    private final E entity;

    /**
     * Creates an entity change event.
     *
     * @param type type of change
     * @param entity changed entity
     * @throws NullPointerException if type or entity is null
     */
    public EntityChangeEvent(ChangeEventType type, E entity) {
        this.type = Objects.requireNonNull(type, "Event type cannot be null");
        this.entity = Objects.requireNonNull(entity, "Event entity cannot be null");
    }

    /**
     * Gets the type of change.
     *
     * @return change event type
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * Gets the entity associated with the change.
     *
     * @return changed entity
     */
    public E getEntity() {
        return entity;
    }
}
