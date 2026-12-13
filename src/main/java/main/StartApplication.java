package main;

import domain.Friendship;
import domain.FriendshipId;
import domain.FriendRequest;
import domain.FriendRequestId;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.factory.RepositoryFactory;
import service.FriendshipService;
import service.FriendRequestService;
import service.ReportService;
import service.UserService;
import ui.MainController;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * JavaFX application entry point that initializes repositories and services.
 */
public class StartApplication extends Application {
    /**
     * Starts the JavaFX application window.
     *
     * @param stage primary application stage
     * @throws IOException if the FXML view cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        RepositoryFactory factory = new RepositoryFactory();
        Validator<User> userValidator = new UserValidator().andThen(user -> {
            if (user.getUsername() == null || user.getUsername().trim().length() < 3) {
                throw new ValidationException("Username is too short! (it must have at least 3 characters)");
            }
            if (user.getUsername().contains(" ")) {
                throw new ValidationException("Username must not contain spaces!");
            }
        });
        Validator<Friendship> friendshipValidator = new FriendshipValidator().andThen(friendship -> {
            if (friendship.getDateFrom().isBefore(LocalDateTime.parse("1990-01-01T00:00:00"))) {
                throw new ValidationException("Friendship date must not be older than 1990!");
            }
            if (friendship.getDateFrom().isAfter(LocalDateTime.now())) {
                throw new ValidationException("Friendship date must not be in the future!");
            }
        });

        Repository<Integer, User> userRepository = factory.createUserRepository(userValidator);
        Repository<FriendshipId, Friendship> friendshipRepository =
                factory.createFriendshipRepository(friendshipValidator);
        Repository<FriendRequestId, FriendRequest> friendRequestRepository =
                factory.createFriendRequestRepository();
        int pageSize = factory.getPageSize();
        UserService userService = new UserService(userRepository, friendshipRepository, pageSize);
        FriendshipService friendshipService =
                new FriendshipService(userRepository, friendshipRepository, pageSize);
        userService.setFriendshipService(friendshipService);
        FriendRequestService friendRequestService =
                new FriendRequestService(userRepository, friendshipRepository, friendshipService,
                        friendRequestRepository);
        ReportService reportService = new ReportService(userRepository, friendshipRepository, friendRequestRepository);

        FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/ui/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/ui/style.css").toExternalForm());
        MainController controller = loader.getController();
        controller.setServices(userService, friendshipService, friendRequestService, reportService);

        stage.setTitle("Social Network");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
