package repository.db;

import domain.Friendship;
import domain.validators.Validator;
import repository.Repository;

public class FriendshipDbRepository implements Repository<Integer, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String user;
    private final String password;

    public FriendshipDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Friendship findById(Integer id) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public Friendship delete(Integer id) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }

    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("JDBC implementation is required for Lab 4.");
    }
}