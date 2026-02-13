package controllers;

import entities.SuiviSante;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import services.SuiviSanteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Contrôleur pour une carte individuelle de SuiviSante
 * Affiche les détails d'un suivi et gère les actions (édition, suppression)
 */
public class SuiviSanteCardController {

    @FXML
    private Label animalLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label diagnosticLabel;

    @FXML
    private Label traitementLabel;

    @FXML
    private Label veterinarieLabel;

    @FXML
    private Label observationsLabel;

    @FXML
    private Label statusBadge;

    @FXML
    private Button editBtn;

    @FXML
    private Button deleteBtn;

    private SuiviSante suivi;
    private SuiviSanteListController listController;
    private SuiviSanteService suiviService;

    @FXML
    public void initialize() {
        suiviService = new SuiviSanteService();
    }

    /**
     * Initialise la carte avec les données d'un suivi
     */
    public void setData(SuiviSante suivi, SuiviSanteListController listController) {
        this.suivi = suivi;
        this.listController = listController;

        // Afficher les détails
        animalLabel.setText("Animal #" + suivi.getId_betail());
        dateLabel.setText(suivi.getDate_suivi().toString());
        diagnosticLabel.setText(suivi.getDiagnostic());
        traitementLabel.setText(suivi.getTraitement());
        veterinarieLabel.setText(suivi.getVeterinaire());
        observationsLabel.setText(suivi.getObservations());
        statusBadge.setText("Enregistré");

        // Apply role-based restrictions
        applyRoleRestrictions();
    }

    /**
     * Applique les restrictions basées sur le rôle de l'utilisateur
     */
    private void applyRoleRestrictions() {
        utils.UserSession session = utils.UserSession.getInstance();

        if (session.isAdmin()) {
            // Hide edit and delete buttons for admin users (read-only access)
            if (editBtn != null) {
                editBtn.setVisible(false);
                editBtn.setManaged(false);
            }
            if (deleteBtn != null) {
                deleteBtn.setVisible(false);
                deleteBtn.setManaged(false);
            }
        }
    }

    /**
     * Édite le suivi
     */
    @FXML
    public void editSuivi() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_form.fxml"));
            Node formNode = loader.load();
            SuiviSanteFormController formController = loader.getController();
            formController.setSuivi(suivi);
            formController.setOnSaveCallback(() -> {
                if (listController != null) {
                    listController.refreshList();
                }
            });

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Modifier le Suivi #" + suivi.getId_suivi());
            dialog.getDialogPane().setContent(formNode);
            dialog.getDialogPane().getButtonTypes().clear();
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            showError("Impossible d'ouvrir le formulaire d'édition.");
        }
    }

    /**
     * Supprime le suivi
     */
    @FXML
    public void deleteSuivi() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer le suivi #" + suivi.getId_suivi() + " ?");
        confirmation.setContentText("Animal: #" + suivi.getId_betail() + "\nDate: " + suivi.getDate_suivi() +
                "\n\nCette action est irréversible.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            new Thread(() -> {
                try {
                    suiviService.supprimer(suivi.getId_suivi());
                    System.out.println("✅ Suivi #" + suivi.getId_suivi() + " supprimé avec succès");

                    if (listController != null) {
                        listController.refreshList();
                    }

                    showSuccess("Suivi supprimé avec succès !");
                } catch (SQLException e) {
                    System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
                    showError("Impossible de supprimer le suivi.\n\n" + e.getMessage());
                }
            }).start();
        }
    }

    /**
     * Affiche un message d'erreur
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche un message de succès
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
