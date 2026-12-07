package util.observer;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe base implementation of the observable notification's mechanism.
 *
 * @param <E> type of entity reported by change events
 */
public class ObservableSupport<E> implements Observable<E> {
    private final CopyOnWriteArrayList<Observer<E>> observers = new CopyOnWriteArrayList<>();

    /**
     * Registers an observer if it is not already registered.
     *
     * @param observer observer to register
     * @throws NullPointerException if observer is null
     */
    @Override
    public void addObserver(Observer<E> observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer, "Observer cannot be null"));
    }

    /**
     * Removes a registered observer.
     *
     * @param observer observer to remove
     */
    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    /**
     * Sends a change event to every registered observer.
     *
     * @param event entity change event
     * @throws NullPointerException if event is null
     */
    @Override
    public void notifyObservers(EntityChangeEvent<E> event) {
        Objects.requireNonNull(event, "Event cannot be null");
        observers.forEach(observer -> observer.update(event));
    }
}
