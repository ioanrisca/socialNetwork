package domain;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite identifier of a friendship.
 */
public final class FriendshipId implements Serializable, Comparable<FriendshipId> {
    /** Smaller normalized user ID. */
    private final Integer idUser1;
    /** Larger normalized user ID. */
    private final Integer idUser2;

    /**
     * Creates a normalized friendship identifier.
     *
     * @param idUser1 ID of the first user
     * @param idUser2 ID of the second user
     * @throws IllegalArgumentException if an ID is null or the IDs are equal
     */
    public FriendshipId(Integer idUser1, Integer idUser2) {
        if (idUser1 == null || idUser2 == null) {
            throw new IllegalArgumentException("Friendship user IDs cannot be null");
        }
        if (idUser1.equals(idUser2)) {
            throw new IllegalArgumentException("Friendship user IDs must be different");
        }
        if (idUser1.compareTo(idUser2) < 0) {
            this.idUser1 = idUser1;
            this.idUser2 = idUser2;
        } else {
            this.idUser1 = idUser2;
            this.idUser2 = idUser1;
        }
    }

    /**
     * Gets the first normalized user ID.
     *
     * @return first user ID
     */
    public Integer getIdUser1() {
        return idUser1;
    }

    /**
     * Gets the second normalized user ID.
     *
     * @return second user ID
     */
    public Integer getIdUser2() {
        return idUser2;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof FriendshipId that)) return false;
        return idUser1.equals(that.idUser1) && idUser2.equals(that.idUser2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUser1, idUser2);
    }

    @Override
    public int compareTo(FriendshipId that) {
        int first = idUser1.compareTo(that.idUser1);
        return first != 0 ? first : idUser2.compareTo(that.idUser2);
    }

    @Override
    public String toString() {
        return "(" + idUser1 + ", " + idUser2 + ")";
    }
}
