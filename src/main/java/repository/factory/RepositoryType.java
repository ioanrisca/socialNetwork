package repository.factory;

/**
 * Enumeration representing the supported persistence mechanisms for repositories.
 */
public enum RepositoryType {
    /**
     * In-memory storage; data is lost when the application terminates.
     */
    MEMORY,

    /**
     * File-based storage; data is persisted across executions in text files.
     */
    FILE,

    /**
     * Relational database persistence using JDBC.
     */
    DATABASE,
}
