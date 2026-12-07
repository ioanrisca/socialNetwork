package util.observer;

/**
 * Types of changes that can be reported by an observable entity.
 */
public enum ChangeEventType {
    /** An entity was added. */
    ADD,
    /** An existing entity was updated. */
    UPDATE,
    /** An entity was deleted. */
    DELETE
}
