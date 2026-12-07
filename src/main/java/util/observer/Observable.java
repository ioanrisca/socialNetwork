package util.observer;

/**
 * Declares subscription operations for an observable entity source.
 *
 * @param <E> type of observed entity
 */
public interface Observable<E> {
    /**
     * Registers an observer.
     *
     * @param observer observer to register
     */
    void addObserver(Observer<E> observer);

    /**
     * Removes an observer.
     *
     * @param observer observer to remove
     */
    void removeObserver(Observer<E> observer);

    /**
     * Sends an entity change event to registered observers.
     *
     * @param event change event to notify
     */
    void notifyObservers(EntityChangeEvent<E> event);
}
