package domain;

import java.time.LocalDateTime;

/**
 * Represents a friendship relationship between two users in the network.
 * Extends the abstract Entity class using an Integer as its identifier.
 */
public class Friendship extends Entity<Integer> {

    /**
     * The identifier of the first user in the friendship (lexicographically smaller).
     */
    private final String idUser1;

    /**
     * The identifier of the second user in the friendship (lexicographically greater).
     */
    private final String idUser2;

    /**
     * The date and time when the friendship was created.
     */
    private LocalDateTime dateFrom;

    /**
     * Constructs a new Friendship with the current timestamp.
     * Ensures consistency by ordering user identifiers lexicographically.
     *
     * @param idUser1 the identifier of the first user
     * @param idUser2 the identifier of the second user
     */
    public Friendship(String idUser1, String idUser2) {
        if (idUser1.compareTo(idUser2) < 0) {
            this.idUser1 = idUser1;
            this.idUser2 = idUser2;
        } else {
            this.idUser1 = idUser2;
            this.idUser2 = idUser1;
        }
        this.dateFrom = LocalDateTime.now();
    }

    /**
     * Constructs a new Friendship with a specified creation date.
     * Ensures consistency by ordering user identifiers lexicographically.
     *
     * @param idUser1  the identifier of the first user
     * @param idUser2  the identifier of the second user
     * @param dateFrom the date and time when the friendship was created
     */
    public Friendship(String idUser1, String idUser2, LocalDateTime dateFrom) {
        if (idUser1.compareTo(idUser2) < 0) {
            this.idUser1 = idUser1;
            this.idUser2 = idUser2;
        } else {
            this.idUser1 = idUser2;
            this.idUser2 = idUser1;
        }
        this.dateFrom = dateFrom;
    }

    /**
     * Gets the identifier of the first user.
     *
     * @return the identifier of the first user
     */
    public String getIdUser1() {
        return idUser1;
    }

    /**
     * Gets the identifier of the second user.
     *
     * @return the identifier of the second user
     */
    public String getIdUser2() {
        return idUser2;
    }

    /**
     * Gets the date and time when the friendship was established.
     *
     * @return a LocalDateTime representing the creation date
     */
    public LocalDateTime getDateFrom() {
        return dateFrom;
    }

    /**
     * Returns a string representation of the friendship entity.
     *
     * @return a string containing the friendship ID, user identifiers, and creation date
     */
    @Override
    public String toString() {
        return "Prietenie{" +
                "id: " + getId() +
                "| idUser1: " + idUser1 +
                "| idUser2: " + idUser2 +
                "| dateFrom: " + dateFrom + "}";
    }
}