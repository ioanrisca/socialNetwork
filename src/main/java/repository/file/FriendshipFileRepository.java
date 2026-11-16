package repository.file;

import domain.Friendship;
import domain.validators.Validator;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * File repository implementation for Friendship entities.
 * Manages file persistence with the format: id;idUser1;idUser2;dateFrom.
 */
public class FriendshipFileRepository extends AbstractFileRepository<Integer, Friendship> {

    /**
     * Constructs a new FriendshipFileRepository and loads data from the specified file.
     *
     * @param validator the validator used to validate Friendship entities
     * @param fileName  the path to the text file used for persistence
     */
    public FriendshipFileRepository(Validator<Friendship> validator, String fileName) {
        super(validator, fileName);
    }

    /**
     * Extracts a Friendship entity from a delimited line read from the file.
     *
     * @param line the line from the file in the format id;idUser1;idUser2;dateFrom
     * @return the Friendship entity created from the parsed line
     * @throws IllegalArgumentException if the line does not contain exactly four fields
     * @throws NumberFormatException    if the id field cannot be parsed into an Integer
     * @throws DateTimeParseException   if the date field cannot be parsed into a LocalDateTime
     */
    @Override
    protected Friendship extractEntity(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Incorrect number of fields: " + fields.length);
        }
        LocalDateTime dateFrom = LocalDateTime.parse(fields[3]);
        Integer id1 = Integer.parseInt(fields[1]);
        Integer id2 = Integer.parseInt(fields[2]);
        Friendship friendship = new Friendship(id1, id2, dateFrom);
        friendship.setId(Integer.parseInt(fields[0]));
        return friendship;
    }

    /**
     * Converts a Friendship entity into a delimited string representation for file storage.
     *
     * @param entity the Friendship entity to be converted
     * @return the formatted string to be written into the file
     */
    @Override
    protected String createEntityAsString(Friendship entity) {
        return entity.getId() + ";" + entity.getIdUser1() + ";" + entity.getIdUser2() + ";" + entity.getDateFrom();
    }
}