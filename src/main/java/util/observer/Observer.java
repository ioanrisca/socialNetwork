package util.observer;

/**
 * Receives entity change notifications from an observable object.
 *
 * @param <E> type of observed entity
 */
@FunctionalInterface
public interface Observer<E> {
    /**
     * Handles an entity change event.
     *
     * @param event change notification
     */
    void update(EntityChangeEvent<E> event);
}
