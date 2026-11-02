package repository.db;

import domain.User;
import domain.validators.Validator;
import repository.Repository;

/**
 * Repository pentru utilizatori cu salvarea in baza de date
 *
 */
public class UserDbRepository implements Repository<String, User> {
    private final Validator<User> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     *
     * @param validator validator pentru User
     * @param url       url baza de date
     * @param user      username baza de date
     * @param password  parola baza de date
     */
    public UserDbRepository(Validator<User> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public User findById(String username) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public User save(User entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public User delete(String username) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public User update(User entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }
}