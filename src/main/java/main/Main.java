package main;

import domain.Friendship;
import domain.User;
import domain.UserCriteria;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.Repository;
import repository.factory.RepositoryFactory;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

public class Main {
    public static void main(String[] args) {
        //filterPredicate();
        //sortUsers();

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
            Repository<String, User> userRepo = factory.createUserRepository(userValidator);
            Repository<Integer, Friendship> friendshipRepo = factory.createFriendshipRepository(friendshipValidator);

            UserService userService = new UserService(userRepo, friendshipRepo);
            FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);

            ConsoleUI ui = new ConsoleUI(userService, friendshipService);
            ui.start();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private static void filterPredicate(){
        RepositoryFactory factory = new RepositoryFactory();
        Repository<String, User> userRepo = factory.createUserRepository(new UserValidator());
        Repository<Integer, Friendship> friendshipRepo = factory.createFriendshipRepository(new FriendshipValidator());
        UserService userService = new UserService(userRepo, friendshipRepo);
        Predicate<User> Denis = UserCriteria.byFirstName("Denis");
        List<User> gasiti = userRepo.findAll(Denis);
        gasiti.forEach(System.out::println);
        System.out.println();

        Predicate<User> DenisandPopovici = UserCriteria.byFirstName("Denis").and(UserCriteria.byLastName("Popovici"));
        List<User> gasitiand =  userRepo.findAll(DenisandPopovici);
        gasitiand.forEach(System.out::println);
        System.out.println();

        Predicate<User> DenisorPopovici = UserCriteria.byFirstName("Denis").or(UserCriteria.byLastName("Popovici"));
        List<User> gasitior =  userRepo.findAll(DenisorPopovici);
        gasitior.forEach(System.out::println);
        System.out.println();

        List<User> lonely = userRepo.findAll(UserCriteria::hasNoFriends);
        lonely.forEach(System.out::println);
        System.out.println();
    }

    private static void sortUsers(){
        RepositoryFactory factory = new RepositoryFactory();
        Repository<String, User> userRepo = factory.createUserRepository(new UserValidator());
        Repository<Integer, Friendship> friendshipRepo = factory.createFriendshipRepository(new FriendshipValidator());
        UserService userService = new UserService(userRepo, friendshipRepo);
        userService.getAllUsers().forEach(System.out::println);
        System.out.println();
    }
}
