package repository.factory;

import domain.Friendship;
import domain.User;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.Repository;
import repository.db.FriendshipDbRepository;
import repository.db.UserDbRepository;
import repository.file.FriendshipFileRepository;
import repository.file.UserFileRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Factory class responsible for creating repository instances based on configuration properties.
 * Implements the Factory Method design pattern to decouple application logic from persistence mechanisms.
 */
public class RepositoryFactory  {
    private final Properties properties;
    private final RepositoryType repositoryType;

    /**
     * Constructs a RepositoryFactory, loading configuration properties from the classpath.
     * Initializes the repository persistence strategy using try-with-resources.
     *
     * @throws RepositoryFactoryException if the configuration file is missing,
     *                                    an I/O error occurs, the repository type is missing,
     *                                    or an unknown repository type is specified
     */
    public RepositoryFactory() {
        properties = new Properties();

        try(InputStream in = getClass().getResourceAsStream("/config.properties")) {
            if(in == null) {
                throw new RepositoryFactoryException("Cannot find config.properties!");
            }
            properties.load(in);

            String type = properties.getProperty("repository.type");
            if(type == null || type.trim().isEmpty()) {
                throw new RepositoryFactoryException("Empty repository.type!");
            }

            this.repositoryType = RepositoryType.valueOf(type.toUpperCase());
        } catch (IOException e) {
            throw new RepositoryFactoryException("Error when reading config.properties!", e);
        } catch (IllegalArgumentException e) {
            throw new RepositoryFactoryException("Invalid repository type in config.properties!", e);
        }
    }

    /**
     /**
     * Creates and returns a User repository according to the configured persistence type.
     *
     * @param validator the validator to be used for User entities
     * @return the instantiated Repository for User entities
     * @throws RepositoryFactoryException if required properties (file path or database credentials)
     *                                    are missing or if the repository type is unsupported
     */
    public Repository<String, User> createUserRepository(Validator <User> validator) {
        switch (this.repositoryType) {
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                String filePath = properties.getProperty("repository.file.utilizatori");
                if(filePath == null || filePath.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.file.utilizatori!");
                }
                return new UserFileRepository(validator, filePath);
            case DATABASE:
                String url = properties.getProperty("repository.db.url");
                if(url == null || url.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.url!");
                }
                String username = properties.getProperty("repository.db.user");
                if(username == null || username.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.username!");
                }
                String password = properties.getProperty("repository.db.password");
                if(password == null || password.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.password!");
                }
                return new UserDbRepository(validator, url, username, password);
            default:
                throw new RepositoryFactoryException("Unknown repository type!");
        }
    }

    /**
     * Creates and returns a Friendship repository according to the configured persistence type.
     *
     * @param validator the validator to be used for Friendship entities
     * @return the instantiated Repository for Friendship entities
     * @throws RepositoryFactoryException if required properties (file path or database credentials)
     *                                    are missing or if the repository type is unsupported
     */
    public Repository<Integer, Friendship> createFriendshipRepository(Validator <Friendship> validator) {
        switch (this.repositoryType) {
            case MEMORY:
                return new InMemoryRepository<>(validator);
            case FILE:
                String filePath = properties.getProperty("repository.file.prietenii");
                if(filePath == null || filePath.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.file.prietenii!");
                }
                return new FriendshipFileRepository(validator, filePath);
            case DATABASE:
                String url = properties.getProperty("repository.db.url");
                if(url == null || url.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.url!");
                }
                String username = properties.getProperty("repository.db.user");
                if(username == null || username.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.username!");
                }
                String password = properties.getProperty("repository.db.password");
                if(password == null || password.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty repository.db.password!");
                }
                return new FriendshipDbRepository(validator, url, username, password);
            default:
                throw new RepositoryFactoryException("Unknown repository type!");
        }
    }

}
