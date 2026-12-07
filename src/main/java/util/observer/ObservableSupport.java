package util.observer;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class ObservableSupport<E> implements Observable<E> {
    private final CopyOnWriteArrayList<Observer<E>> observers = new CopyOnWriteArrayList<>();

    @Override
    public void addObserver(Observer<E> observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer, "Observer cannot be null"));
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(EntityChangeEvent<E> event) {
        Objects.requireNonNull(event, "Event cannot be null");
        observers.forEach(observer -> observer.update(event));
    }
}
