package util;

/**
 * Container class representing a single page of data in a paginated result set.
 * Holds both the elements of the current page and the total number of elements
 * across all pages.
 *
 * @param <E> the type of entities contained in this page
 */
public class Page<E> {

    private Iterable<E> entitiesOnPage;
    private int totalNumberOfElements;

    /**
     * Constructs a new {@code Page} instance.
     *
     * @param entitiesOnPage        the elements contained on the current page
     * @param totalNumberOfElements the total count of elements matching the query
     */
    public Page(Iterable<E> entitiesOnPage, int totalNumberOfElements) {
        this.entitiesOnPage = entitiesOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Retrieves the total count of elements across all pages.
     *
     * @return the total number of elements
     */
    public int  getTotalNumberOfElements() {
        return totalNumberOfElements;
    }

    /**
     * Retrieves the elements contained on the current page.
     *
     * @return an {@link Iterable} of elements on this page
     */
    public Iterable<E> getElementsOnPage() {
        return entitiesOnPage;
    }

}
