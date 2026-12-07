package main;

import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import domain.UserCriteria;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.RepositoryException;
import repository.factory.RepositoryFactoryException;
import repository.Repository;
import repository.factory.RepositoryFactory;
import service.FriendshipService;
import service.ServiceException;
import service.UserService;
import ui.ConsoleUI;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

/**
 * The main entry point of the Social Network application.
 * Responsible for bootstrapping the application, configuring validators,
 * instantiating repositories via the factory, assembling services,
 * and starting the user interface.
 */
public class Main {

    /**
     * The main method that configures and launches the application.
     * It defines custom validation rules, initializes the repository layer,
     * injects dependencies into the service layer, and delegates control to the UI.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        //filterPredicate();

        try{
            Validator<User> ubaseValidator = new UserValidator();
            Validator<User> ucustomRule = user ->{
              if(user.getUsername() == null || user.getUsername().trim().length() < 3){
                  throw new ValidationException("Username is too short! (it must have at least 3 characters)");
              }
              if(user.getUsername().contains(" ")){
                  throw new ValidationException("Username must not contain spaces!");
              }
            };
            Validator<User> userValidator = ubaseValidator.andThen(ucustomRule);


            Validator<Friendship> fbaseValidator = new FriendshipValidator();
            Validator<Friendship> fcustomRule = friendship ->{
                if(friendship.getDateFrom().isBefore(LocalDateTime.parse("1990-01-01T00:00:00"))) {
                    throw new ValidationException("Friendship date must not pe older that 1990!");
                }
                if(friendship.getDateFrom().isAfter(LocalDateTime.now())) {
                    throw new ValidationException("Friendship date must not be in the future!");
                }
            };
            Validator<Friendship> friendshipValidator = fbaseValidator.andThen(fcustomRule);

            RepositoryFactory factory = new RepositoryFactory();
            Repository<Integer, User> userRepo = factory.createUserRepository(userValidator);
            Repository<FriendshipId, Friendship> friendshipRepo = factory.createFriendshipRepository(friendshipValidator);
            int pageSize = factory.getPageSize();

            UserService userService = new UserService(userRepo, friendshipRepo, pageSize);
            FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo,  pageSize);
            userService.setFriendshipService(friendshipService);

            ConsoleUI ui = new ConsoleUI(userService, friendshipService);
            ui.start();
        } catch (ValidationException | RepositoryException | IllegalArgumentException
                 | RepositoryFactoryException | ServiceException e) {
            System.err.println("Error: " + e.getMessage());
        }

    }

}
