package utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;
import java.util.Optional;

/**
 * Utility class for displaying styled dialogs that match the application's dark
 * theme.
 */
public class DialogUtils {

    private static final String CSS_PATH = "/css/styles-dark.css";

    /**
     * Shows a success notification.
     * 
     * @param message The message to display.
     */
    public static void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès ✅");
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleDialog(alert);
        alert.showAndWait();
    }

    /**
     * Shows an error notification.
     * 
     * @param message The message to display.
     */
    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur ❌");
        alert.setHeaderText("Une erreur est survenue");
        alert.setContentText(message);
        styleDialog(alert);
        alert.show();
    }

    /**
     * Shows a warning notification (typically for validation/control saisie).
     * 
     * @param message The message to display.
     */
    public static void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention ⚠️");
        alert.setHeaderText("Validation");
        alert.setContentText(message);
        styleDialog(alert);
        alert.showAndWait();
    }

    /**
     * Shows a confirmation dialog.
     * 
     * @param title   The dialog title.
     * @param header  The header text.
     * @param content The content text.
     * @return An Optional containing the ButtonType clicked.
     */
    public static Optional<ButtonType> showConfirmation(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        styleDialog(alert);
        return alert.showAndWait();
    }

    /**
     * Applies the dark theme CSS to the dialog.
     * 
     * @param alert The alert to style.
     */
    private static void styleDialog(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(DialogUtils.class.getResource(CSS_PATH).toExternalForm());
        dialogPane.getStyleClass().add("dialog-pane");

        // Set the stage icon if needed, or just ensure it stays on top
        Stage stage = (Stage) dialogPane.getScene().getWindow();
        stage.setAlwaysOnTop(true);
    }
}
