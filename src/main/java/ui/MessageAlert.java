package ui;

import javafx.scene.control.Alert;

/**
 * Utility class for displaying JavaFX information and error dialogs.
 */
public final class MessageAlert {
    private MessageAlert() {
    }

    /**
     * Displays an information dialog.
     *
     * @param title dialog title
     * @param message dialog content
     */
    public static void showMessage(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Displays an error dialog with the specified text.
     *
     * @param title dialog title
     * @param message dialog content
     */
    public static void showErrorMessage(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    /**
     * Displays an operation-failure dialog using the exception message.
     *
     * @param exception exception that caused the failure
     */
    public static void showErrorMessage(RuntimeException exception) {
        showErrorMessage("Operation failed", exception.getMessage());
    }

    /**
     * Creates and displays a modal alert with a fallback for blank message text.
     *
     * @param type JavaFX alert type
     * @param title alert title
     * @param message alert body text
     */
    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null || message.isBlank() ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }
}
