package util;

/**
 * Encapsulates pagination request parameters, including the zero-based page index
 * and the maximum number of items to display per page.
 */
public class Pageable {

    private int pageNumber;
    private int pageSize;

    /**
     * Constructs a new {@code Pageable} instance with validation for pagination bounds.
     *
     * @param pageNumber the zero-based index of the requested page; must be greater than or equal to 0
     * @param pageSize   the number of items to include in a page; must be strictly greater than 0
     * @throws IllegalArgumentException if {@code pageNumber < 0} or {@code pageSize <= 0}
     */
    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number must be greater than or equal to 0.");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be strictly greater than 0.");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Retrieves the zero-based index of the requested page.
     *
     * @return the page number
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Retrieves the maximum number of items per page.
     *
     * @return the page size
     */
    public int  getPageSize() {
        return pageSize;
    }

    /**
     * Returns the zero-based offset of the first item on the requested page.
     *
     * @return the pagination offset
     */
    public long getOffset() {
        return (long) pageNumber * pageSize;
    }
}
