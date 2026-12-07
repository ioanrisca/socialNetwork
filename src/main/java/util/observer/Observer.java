package util.observer;

@FunctionalInterface
public interface Observer<E> {
    void update(EntityChangeEvent<E> event);
}
