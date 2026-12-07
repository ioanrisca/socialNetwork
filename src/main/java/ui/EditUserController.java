package ui;

import domain.User;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.ServiceException;
import service.UserService;

/**
 * JavaFX controller for creating or editing a user.
 */
public class EditUserController {
    @FXML private TextField usernameField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;

    private UserService userService;
    private User user;

    /**
     * Sets the user service used to persist changes.
     *
     * @param userService user service
     */
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Sets the user to edit, or null when creating a new user.
     *
     * @param user user to edit
     */
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            usernameField.setText(user.getUsername());
            firstNameField.setText(user.getFirstname());
            lastNameField.setText(user.getLastname());
        }
    }

    @FXML
    private void save() {
        try {
            if (user == null) {
                userService.addUser(usernameField.getText(), firstNameField.getText(), lastNameField.getText());
            } else {
                userService.updateUser(user.getId(), usernameField.getText(),
                        firstNameField.getText(), lastNameField.getText());
            }
            ((Stage) usernameField.getScene().getWindow()).close();
        } catch (ServiceException | IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(exception);
        }
    }

    @FXML
    private void cancel() {
        ((Stage) usernameField.getScene().getWindow()).close();
    }
}
