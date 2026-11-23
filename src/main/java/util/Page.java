package util;

public class Page<E> {

    private Iterable<E> entitiesOnPage;
    private int totalNumberOfElements;

    public Page(Iterable<E> entitiesOnPage, int totalNumberOfElements) {
        this.entitiesOnPage = entitiesOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public Iterable<E> getEntitiesOnPage() {
        return entitiesOnPage;
    }

    public int  getTotalNumberOfElements() {
        return totalNumberOfElements;
    }

    public Iterable<E> getElementsOnPage() {
        return entitiesOnPage;
    }

}
