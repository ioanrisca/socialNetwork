package main;

import domain.Friendship;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.Validator;
import repository.Repository;
import repository.factory.RepositoryFactory;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        try{
            Validator<User> userValidator = new UserValidator();
            Validator<Friendship> friendshipValidator = new FriendshipValidator();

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
}
