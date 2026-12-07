package ui;

import javafx.scene.control.Alert;

public final class MessageAlert {
    private MessageAlert() {
    }

    public static void showMessage(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    public static void showErrorMessage(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    public static void showErrorMessage(RuntimeException exception) {
        showErrorMessage("Operation failed", exception.getMessage());
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null || message.isBlank() ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }
}
