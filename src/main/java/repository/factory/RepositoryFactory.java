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
 * fabrica un obiect de tip repository in functie de proprietatile primite
 */
public class RepositoryFactory  {
    private final Properties properties;
    private final RepositoryType repositoryType;

    /**
     * extrage proprietatiele din fisierul de configuratii si atribuie tipul repository ului
     * @throws RepositoryFactoryException:  1. nu gasete fisierul de configuratii
     *                                      2. nu este specificat tipul
     *                                      3. sunt erori la citirea din fisierul de confuguratii
     *                                      4. tipul este invalid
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
     * creeaza si returneaza un repo pentru utilizatori in funtie de proprietati
     * @param validator pentru user
     * @return repoul creat
     * @throws RepositoryFactoryException 1. nu este specificata calea catre fisier
     *                                      2. tipul repo ului nu este cunoscut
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
     * creeaza si returneaza un repo pentru prietenii in funtie de proprietati
     * @param validator pentru friendship
     * @return repoul creat
     *@throws RepositoryFactoryException 1. nu este specificata calea catre fisier
     *                                      2. tipul repo ului nu este cunoscut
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
                String username = properties.getProperty("repository.db.username");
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
