package ui;

import domain.User;
import service.FriendRequestService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import service.ServiceException;
import service.FriendshipService;
import service.UserService;

import java.util.ArrayList;
import java.util.List;

public class MainController {
    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> firstNameColumn;

    @FXML
    private TableColumn<User, String> lastNameColumn;

    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService friendRequestService;

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstname"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastname"));
    }

    public void setServices(UserService userService, FriendshipService friendshipService,
                            FriendRequestService friendRequestService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.friendRequestService = friendRequestService;
        userService.addObserver(event -> refreshUsers());
        refreshUsers();
    }

    @FXML
    private void refreshUsers() {
        if (userService == null) {
            return;
        }
        try {
            List<User> users = new ArrayList<>();
            userService.getAllUsers().forEach(users::add);
            usersTable.setItems(FXCollections.observableArrayList(users));
        } catch (ServiceException exception) {
            MessageAlert.showErrorMessage("Unable to load users", exception.getMessage());
        }
    }
}
