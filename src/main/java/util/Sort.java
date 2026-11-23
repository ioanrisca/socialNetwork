package util;

/**
 * Record representing sorting criteria applied to paginated queries.
 * Holds the target field name and the sorting direction.
 *
 * @param field     the entity field or property name to sort by
 * @param ascending {@code true} for ascending order, {@code false} for descending order
 */
public record Sort(String field, boolean ascending) {

}
