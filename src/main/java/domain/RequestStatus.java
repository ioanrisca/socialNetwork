package domain;

/**
 * Legacy status values for persisted friend requests.
 */
public enum RequestStatus {
    /** Request is waiting for a response. */
    PENDING,
    /** Request was approved. */
    APPROVED,
    /** Request was rejected. */
    REJECTED
}
