package ui;

import domain.FriendRequest;
import domain.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import service.FriendRequestService;
import service.FriendshipService;
import service.ServiceException;
import service.UserService;
import util.Page;
import util.Pageable;
import util.observer.EntityChangeEvent;
import util.observer.Observer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JavaFX controller for the main social network view.
 * Coordinates user, friendship, friend-request and pagination operations.
 */
public class MainController implements Observer<User> {
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;
    @FXML private Label usersPageLabel;
    @FXML private Button previousUsersButton;
    @FXML private Button nextUsersButton;
    @FXML private TableView<User> friendsTable;
    @FXML private TableColumn<User, String> friendUsernameColumn;
    @FXML private TableColumn<User, String> friendFirstNameColumn;
    @FXML private TableColumn<User, String> friendLastNameColumn;
    @FXML private Label friendsPageLabel;
    @FXML private Button previousFriendsButton;
    @FXML private Button nextFriendsButton;
    @FXML private TableView<FriendRequest> requestsTable;
    @FXML private TableColumn<FriendRequest, String> requestSenderColumn;
    @FXML private TableColumn<FriendRequest, String> requestDateColumn;
    @FXML private ComboBox<User> requestTargetCombo;
    @FXML private Button acceptRequestButton;
    @FXML private Button rejectRequestButton;

    private final ObservableList<User> users = FXCollections.observableArrayList();
    private final ObservableList<User> friends = FXCollections.observableArrayList();
    private final ObservableList<FriendRequest> incomingRequests = FXCollections.observableArrayList();
    private final Map<Integer, String> usernamesById = new HashMap<>();
    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService friendRequestService;
    private User selectedUser;
    private int usersPage;
    private int friendsPage;
    private int usersPageCount;
    private int friendsPageCount;

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstname"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastname"));
        friendUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstname"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastname"));
        requestSenderColumn.setCellValueFactory(request ->
                new javafx.beans.property.ReadOnlyStringWrapper(senderName(request.getValue())));
        requestDateColumn.setCellValueFactory(request ->
                new javafx.beans.property.ReadOnlyStringWrapper(request.getValue().getCreatedAt().toString()));
        requestTargetCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getUsername();
            }

            @Override
            public User fromString(String value) {
                return null;
            }
        });

        usersTable.setItems(users);
        friendsTable.setItems(friends);
        requestsTable.setItems(incomingRequests);
        previousFriendsButton.setDisable(true);
        nextFriendsButton.setDisable(true);
        acceptRequestButton.setDisable(true);
        rejectRequestButton.setDisable(true);
        requestsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldRequest, request) -> {
            acceptRequestButton.setDisable(request == null);
            rejectRequestButton.setDisable(request == null);
        });
        usersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldUser, user) -> {
            selectedUser = user;
            friendsPage = 0;
            refreshSelectedUserData();
        });
    }

    /**
     * Injects application services and registers UI observers.
     *
     * @param userService user management service
     * @param friendshipService friendship management service
     * @param friendRequestService friend-request management service
     */
    public void setServices(UserService userService, FriendshipService friendshipService,
                            FriendRequestService friendRequestService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.friendRequestService = friendRequestService;
        userService.addObserver(this);
        friendshipService.addObserver(event -> runOnUiThread(this::refreshSelectedUserData));
        friendRequestService.addObserver(event -> runOnUiThread(this::refreshSelectedUserData));
        refreshUsers();
    }

    /**
     * Refreshes the user page after a user entity changes.
     *
     * @param event entity change event
     */
    @Override
    public void update(EntityChangeEvent<User> event) {
        runOnUiThread(this::refreshUsers);
    }

    @FXML
    private void refreshUsers() {
        if (userService == null) return;
        Integer selectedId = selectedUser == null ? null : selectedUser.getId();
        try {
            Page<User> page = userService.getUsersOnPage(new Pageable(usersPage, userService.getPageSize()));
            usersPageCount = pageCount(page.getTotalNumberOfElements(), userService.getPageSize());
            if (usersPageCount > 0 && usersPage >= usersPageCount) {
                usersPage = usersPageCount - 1;
                page = userService.getUsersOnPage(new Pageable(usersPage, userService.getPageSize()));
            }
            replaceItems(users, page.getElementsOnPage());
            usersPageLabel.setText(pageLabel(usersPage, usersPageCount));
            previousUsersButton.setDisable(usersPage <= 0);
            nextUsersButton.setDisable(usersPage + 1 >= usersPageCount);

            User restoredSelection = selectedId == null ? null : users.stream()
                    .filter(user -> selectedId.equals(user.getId()))
                    .findFirst().orElse(null);
            if (restoredSelection == null && selectedId != null) {
                selectedUser = null;
                refreshSelectedUserData();
            } else if (restoredSelection != null) {
                usersTable.getSelectionModel().select(restoredSelection);
            }
            refreshRequestTargets();
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    @FXML
    private void previousUsersPage() {
        if (usersPage > 0) {
            usersPage--;
            refreshUsers();
        }
    }

    @FXML
    private void nextUsersPage() {
        if (usersPage + 1 < usersPageCount) {
            usersPage++;
            refreshUsers();
        }
    }

    @FXML
    private void previousFriendsPage() {
        if (friendsPage > 0) {
            friendsPage--;
            refreshFriends();
        }
    }

    @FXML
    private void nextFriendsPage() {
        if (friendsPage + 1 < friendsPageCount) {
            friendsPage++;
            refreshFriends();
        }
    }

    @FXML
    private void addUser() {
        openUserEditor(null);
    }

    @FXML
    private void editUser() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user == null) {
            MessageAlert.showErrorMessage("Edit user", "Select a user to edit.");
            return;
        }
        openUserEditor(user);
    }

    @FXML
    private void deleteUser() {
        User user = usersTable.getSelectionModel().getSelectedItem();
        if (user == null) {
            MessageAlert.showErrorMessage("Delete user", "Select a user to delete.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete user");
        confirmation.setHeaderText("Delete " + user.getUsername() + "?");
        confirmation.setContentText("This also removes the user's friendships.");
        Optional<ButtonType> answer = confirmation.showAndWait();
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                userService.removeUser(user.getUsername());
            } catch (ServiceException | IllegalArgumentException exception) {
                MessageAlert.showErrorMessage(exception);
            }
        }
    }

    @FXML
    private void sendFriendRequest() {
        User target = requestTargetCombo.getValue();
        if (selectedUser == null || target == null) {
            MessageAlert.showErrorMessage("Friend request", "Select a user and a recipient.");
            return;
        }
        try {
            friendRequestService.sendRequest(selectedUser.getId(), target.getId());
            MessageAlert.showMessage("Friend request", "Friend request sent.");
            refreshSelectedUserData();
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    @FXML
    private void acceptFriendRequest() {
        respondToSelectedRequest(FriendRequest.Status.ACCEPTED);
    }

    @FXML
    private void rejectFriendRequest() {
        respondToSelectedRequest(FriendRequest.Status.REJECTED);
    }

    private void respondToSelectedRequest(FriendRequest.Status status) {
        FriendRequest request = requestsTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null || request == null) {
            MessageAlert.showErrorMessage("Friend request", "Select an incoming request first.");
            return;
        }
        try {
            friendRequestService.respondToRequest(request.getId(), selectedUser.getId(), status);
            refreshSelectedUserData();
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    private void openUserEditor(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/edit-user-view.fxml"));
            Scene scene = new Scene(loader.load());
            EditUserController controller = loader.getController();
            controller.setUserService(userService);
            controller.setUser(user);
            Stage dialog = new Stage();
            dialog.setTitle(user == null ? "Add user" : "Edit user");
            dialog.initModality(Modality.APPLICATION_MODAL);
            Window owner = usersTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.setScene(scene);
            dialog.showAndWait();
        } catch (IOException exception) {
            MessageAlert.showErrorMessage("Unable to open user editor", exception.getMessage());
        }
    }

    private void refreshSelectedUserData() {
        if (selectedUser == null || userService == null) {
            friends.clear();
            incomingRequests.clear();
            friendsPageLabel.setText("Page 0 of 0");
            previousFriendsButton.setDisable(true);
            nextFriendsButton.setDisable(true);
            refreshRequestTargets();
            return;
        }
        refreshFriends();
        try {
            refreshIncomingRequests();
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
        refreshRequestTargets();
    }

    private void refreshFriends() {
        if (selectedUser == null) return;
        try {
            Page<User> page = friendshipService.getFriendsOnPage(
                    selectedUser.getUsername(), new Pageable(friendsPage, friendshipService.getPageSize()));
            friendsPageCount = pageCount(page.getTotalNumberOfElements(), friendshipService.getPageSize());
            if (friendsPageCount > 0 && friendsPage >= friendsPageCount) {
                friendsPage = friendsPageCount - 1;
                page = friendshipService.getFriendsOnPage(
                        selectedUser.getUsername(), new Pageable(friendsPage, friendshipService.getPageSize()));
            }
            replaceItems(friends, page.getElementsOnPage());
            friendsPageLabel.setText(pageLabel(friendsPage, friendsPageCount));
            previousFriendsButton.setDisable(friendsPage <= 0);
            nextFriendsButton.setDisable(friendsPage + 1 >= friendsPageCount);
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    private void refreshIncomingRequests() {
        List<FriendRequest> requests = new ArrayList<>();
        friendRequestService.getAllRequests().stream()
                .filter(request -> request.getReceiverId().equals(selectedUser.getId()))
                .filter(request -> request.getStatus() == FriendRequest.Status.PENDING)
                .forEach(requests::add);
        incomingRequests.setAll(requests);
    }

    private String senderName(FriendRequest request) {
        return usernamesById.getOrDefault(request.getSenderId(), "User " + request.getSenderId());
    }

    private void refreshRequestTargets() {
        if (userService == null || selectedUser == null) {
            requestTargetCombo.getItems().clear();
            requestTargetCombo.setValue(null);
            requestTargetCombo.setDisable(true);
            return;
        }
        try {
            List<User> targets = new ArrayList<>();
            usernamesById.clear();
            userService.getAllUsers().forEach(user -> {
                usernamesById.put(user.getId(), user.getUsername());
                if (!user.getId().equals(selectedUser.getId())) targets.add(user);
            });
            requestTargetCombo.setItems(FXCollections.observableArrayList(targets));
            requestTargetCombo.setDisable(targets.isEmpty());
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    private static void replaceItems(ObservableList<User> target, Iterable<User> source) {
        List<User> items = new ArrayList<>();
        source.forEach(items::add);
        target.setAll(items);
    }

    private static int pageCount(int total, int pageSize) {
        return (int) Math.ceil((double) total / pageSize);
    }

    private static String pageLabel(int page, int pageCount) {
        return pageCount == 0 ? "Page 0 of 0" : "Page " + (page + 1) + " of " + pageCount;
    }

    private static void runOnUiThread(Runnable action) {
        if (Platform.isFxApplicationThread()) action.run();
        else Platform.runLater(action);
    }
}
