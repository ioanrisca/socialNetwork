package repository.factory;

import domain.Friendship;
import domain.FriendshipId;
import domain.FriendRequest;
import domain.FriendRequestId;
import domain.User;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.Repository;
import repository.db.FriendshipDbRepository;
import repository.db.FriendRequestDbRepository;
import repository.db.UserDbRepository;
import repository.file.FriendshipFileRepository;
import repository.file.FriendRequestFileRepository;
import repository.file.UserFileRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/**
 * Factory class responsible for creating repository instances based on configuration properties.
 * Implements the Factory Method design pattern to decouple application logic from persistence mechanisms.
 */
public class RepositoryFactory  {
    private final Properties properties;
    private final RepositoryType repositoryType;

    private final Map<RepositoryType, Function<Validator<User>, Repository<Integer, User>>> userRepoMap;
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<FriendshipId, Friendship>>> friendshipRepoMap;

    /**
     * Constructs a RepositoryFactory, reads the configuration file, and initializes strategy mappings.
     *
     * @throws RepositoryFactoryException if the configuration file is missing, cannot be read,
     *                                    or defines an invalid or missing repository type
     */
    public RepositoryFactory() {
        properties = new Properties();
        userRepoMap = new EnumMap<>(RepositoryType.class);
        friendshipRepoMap = new EnumMap<>(RepositoryType.class);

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

            initializeUserRepoMap();
            initializeFriendshipRepoMap();
        } catch (IOException e) {
            throw new RepositoryFactoryException("Error when reading config.properties!", e);
        } catch (IllegalArgumentException e) {
            throw new RepositoryFactoryException("Invalid repository type in config.properties!", e);
        }
    }

    /**
     * Populates the strategy map with supplier functions for User repositories.
     */
    private void initializeUserRepoMap() {
        userRepoMap.put(RepositoryType.MEMORY, InMemoryRepository::new);

        userRepoMap.put(RepositoryType.FILE, validator -> {
            String filePath = properties.getProperty("repository.file.utilizatori");
            if (filePath == null || filePath.trim().isEmpty()) throw new RepositoryFactoryException("Empty file path!");
            return new UserFileRepository(validator, filePath);
        });

        userRepoMap.put(RepositoryType.DATABASE, validator -> {
            String url = properties.getProperty("repository.db.url");
            String username = properties.getProperty("repository.db.user");
            String password = properties.getProperty("repository.db.password");
            if (url == null || username == null || password == null) throw new RepositoryFactoryException("Missing DB properties!");
            return new UserDbRepository(validator, url, username, password);
        });
    }

    /**
     * Populates the strategy map with supplier functions for Friendship repositories.
     */
    private void initializeFriendshipRepoMap() {
        friendshipRepoMap.put(RepositoryType.MEMORY, InMemoryRepository::new);  //referinta la constructor

        friendshipRepoMap.put(RepositoryType.FILE, validator -> {
            String filePath = properties.getProperty("repository.file.prietenii");
            if (filePath == null || filePath.trim().isEmpty()) throw new RepositoryFactoryException("Empty file path!");
            return new FriendshipFileRepository(validator, filePath);
        });

        friendshipRepoMap.put(RepositoryType.DATABASE, validator -> {
            String url = properties.getProperty("repository.db.url");
            String username = properties.getProperty("repository.db.user");
            String password = properties.getProperty("repository.db.password");
            if (url == null || username == null || password == null) throw new RepositoryFactoryException("Missing DB properties!");
            return new FriendshipDbRepository(validator, url, username, password);
        });
    }

    /**
     * Creates and returns a User repository based on the configured persistence strategy.
     *
     * @param validator the entity validator to be used by the repository
     * @return the configured Repository instance for User entities
     * @throws RepositoryFactoryException if the configured strategy is unsupported or missing
     */
    public Repository<Integer, User> createUserRepository(Validator <User> validator) {
        Function<Validator<User>, Repository<Integer, User>> supplier = userRepoMap.get(this.repositoryType);
        if (supplier == null) {
            throw new RepositoryFactoryException("Unsupported repository type: " + this.repositoryType);
        }
        return supplier.apply(validator);
    }

    /**
     * Creates and returns a Friendship repository based on the configured persistence strategy.
     *
     * @param validator the entity validator to be used by the repository
     * @return the configured Repository instance for Friendship entities
     * @throws RepositoryFactoryException if the configured strategy is unsupported or missing
     */
    public Repository<FriendshipId, Friendship> createFriendshipRepository(Validator <Friendship> validator) {
        Function<Validator<Friendship>, Repository<FriendshipId, Friendship>> supplier = friendshipRepoMap.get(this.repositoryType);
        if (supplier == null) {
            throw new RepositoryFactoryException("Unsupported repository type: " + this.repositoryType);
        }
        return supplier.apply(validator);
    }

    /**
     * Creates a database repository for friend requests using the configured connection.
     *
     * @return repository that persists requests and their response statuses
     * @throws RepositoryFactoryException if database connection properties are missing
     */
    public Repository<FriendRequestId, FriendRequest> createFriendRequestRepository() {
        return switch (repositoryType) {
            case MEMORY -> new InMemoryRepository<>(request -> {
                if (request == null) {
                    throw new IllegalArgumentException("Friend request cannot be null!");
                }
                if (request.getSenderId() == null || request.getReceiverId() == null
                        || request.getSenderId().equals(request.getReceiverId())) {
                    throw new IllegalArgumentException("Invalid friend request participants!");
                }
                if (request.getCreatedAt() == null || request.getStatus() == null) {
                    throw new IllegalArgumentException("Friend request date and status cannot be null!");
                }
            });
            case FILE -> {
                String filePath = properties.getProperty("repository.file.friendRequests");
                if (filePath == null || filePath.trim().isEmpty()) {
                    throw new RepositoryFactoryException("Empty friend-request file path!");
                }
                yield new FriendRequestFileRepository(filePath);
            }
            case DATABASE -> {
                String url = properties.getProperty("repository.db.url");
                String username = properties.getProperty("repository.db.user");
                String password = properties.getProperty("repository.db.password");
                if (url == null || username == null || password == null) {
                    throw new RepositoryFactoryException("Missing DB properties!");
                }
                yield new FriendRequestDbRepository(url, username, password);
            }
        };
    }

    /**
     * Reads and validates the configured page size.
     *
     * @return configured number of elements per page
     * @throws RepositoryFactoryException if the property is missing or invalid
     */
    public int getPageSize() {
        try {
            int pageSize = Integer.parseInt(properties.getProperty("repository.page.size", "3").trim());
            if (pageSize <= 0) {
                throw new RepositoryFactoryException("Repository page size must be strictly greater than 0!");
            }
            return pageSize;
        } catch (NumberFormatException e) {
            throw new RepositoryFactoryException("Invalid repository page size in config.properties!", e);
        }
    }
}
