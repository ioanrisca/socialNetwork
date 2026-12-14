package repository.file;

import domain.Entity;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.InMemoryRepository;
import repository.RepositoryException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Abstract repository that persists entities both in memory and in a text file.
 * Extends InMemoryRepository and synchronizes all create, update, and delete operations to disk.
 *
 * @param <ID> the type of the identifier of the entity
 * @param <E>  the type of the entity extending Entity
 */
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    /**
     * The path to the text file used for persistence.
     */
    private final String fileName;

    /**
     * Constructs a new AbstractFileRepository, initializes the validator, and loads data from the file.
     *
     * @param validator the validator used to validate stored entities
     * @param fileName  the path to the text file
     */
    public AbstractFileRepository(Validator<E> validator, String fileName) {
        super(validator);
        this.fileName = fileName;
        loadData();
    }

    /**
     * Extracts an entity from a line read from the file.
     *
     * @param line the text line from the file
     * @return the constructed entity
     */
    protected abstract E extractEntity(String line);

    /**
     * Converts an entity into a formatted string suitable for file storage.
     *
     * @param entity the entity to be serialized into string format
     * @return the formatted line to be written into the file
     */
    protected abstract String createEntityAsString(E entity);

    /**
     * Reads all lines from the file and populates the in-memory repository.
     * Corrupted or invalid lines are ignored, and if the file does not exist,
     * the repository starts empty.
     *
     * @throws RepositoryException if an I/O error occurs while reading the file
     */
    private void loadData() {
        try (Stream<String> stream = Files.lines(Paths.get(fileName))) {

            stream.filter(line -> !line.isBlank()).forEach(line -> {
                try{
                    E entity = extractEntity(line);
                    validator.validate(entity);
                    super.save(entity);
                } catch (ValidationException | DateTimeParseException | IllegalArgumentException e){
                    System.out.println("In file: " + fileName + " Line: " + line + " is corrupted or invalid: " +
                            e.getMessage());
                }
            });

        } catch (NoSuchFileException e) {
            System.out.println("The file " + fileName + " was not found. Empty repository");
        } catch (IOException e) {
            throw new RepositoryException("Fatal error when reading file " + fileName, e);
        }
    }

    /**
     * Rewrites the entire file with all entities currently in memory.
     *
     * @throws RepositoryException if an I/O error occurs while writing to the file
     */
    protected void writeToFile() {
        try {
            Path path = Paths.get(fileName);
            List<String> lines = StreamSupport.stream(findAll().spliterator(), false).
                                    map(this::createEntityAsString).collect(Collectors.toList());
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(path, lines);

        } catch (IOException e) {
            throw new RepositoryException("Fatal error when writing file " + fileName, e);
        }
    }

    /**
     * Saves an entity to the in-memory storage and persists changes to the file.
     *
     * @param entity the entity to be saved; must not be null
     * @return null if the entity was successfully saved, or the existing entity if the ID already exists
     * @throws ValidationException      if the entity fails validation
     * @throws IllegalArgumentException if the provided entity is null
     * @throws RepositoryException     if an I/O error occurs while persisting to file
     */
    @Override
    public E save(E entity) {
        E result = super.save(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }

    /**
     * Updates an entity in memory and persists changes to the file.
     *
     * @param entity the entity containing updated data; must not be null
     * @return null if the entity was updated successfully, or the entity itself if it does not exist
     * @throws ValidationException      if the entity fails validation
     * @throws IllegalArgumentException if the provided entity is null
     * @throws RepositoryException     if an I/O error occurs while persisting to file
     */
    @Override
    public E update(E entity) {
        E result = super.update(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }

    /**
     * Deletes an entity by its identifier from memory and updates the file.
     *
     * @param id the identifier of the entity to be deleted; must not be null
     * @return the removed entity, or null if no entity with the given ID was found
     * @throws IllegalArgumentException if the provided ID is null
     * @throws RepositoryException     if an I/O error occurs while persisting to file
     */
    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) {
            writeToFile();
        }
        return result;
    }
}