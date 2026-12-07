package util.observer;

import java.util.Objects;

public final class EntityChangeEvent<E> {
    private final ChangeEventType type;
    private final E entity;

    public EntityChangeEvent(ChangeEventType type, E entity) {
        this.type = Objects.requireNonNull(type, "Event type cannot be null");
        this.entity = Objects.requireNonNull(entity, "Event entity cannot be null");
    }

    public ChangeEventType getType() {
        return type;
    }

    public E getEntity() {
        return entity;
    }
}
