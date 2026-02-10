package controllers;

import entities.Betail;
import entities.SuiviSante;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.BetailService;
import services.SuiviSanteService;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour le formulaire d'ajout/modification d'un suivi de santé
 * Gère la validation et la sauvegarde des données
 */
public class SuiviSanteFormController {

    @FXML
    private ComboBox<String> animalField;

    @FXML
    private DatePicker dateField;

    @FXML
    private TextArea diagnosticField;

    @FXML
    private TextArea traitementField;

    @FXML
    private TextField veterinarieField;

    @FXML
    private TextArea observationsField;

    private SuiviSanteService suiviService;
    private BetailService betailService;
    private SuiviSante currentSuivi;
    private Runnable onSaveCallback;
    private java.util.List<Betail> animaux;

    @FXML
    public void initialize() {
        suiviService = new SuiviSanteService();
        betailService = new BetailService();
        dateField.setValue(LocalDate.now());
        loadAnimaux();
    }

    /**
     * Charge la liste des animaux
     */
    private void loadAnimaux() {
        new Thread(() -> {
            try {
                animaux = betailService.afficher();
                Platform.runLater(() -> {
                    for (Betail a : animaux) {
                        animalField.getItems().add(a.getId_betail() + " - " + a.getType() + " (" + a.getRace() + ")");
                    }
                });
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors du chargement des animaux : " + e.getMessage());
            }
        }).start();
    }

    /**
     * Définit le suivi à éditer (null pour un nouveau suivi)
     */
    public void setSuivi(SuiviSante suivi) {
        this.currentSuivi = suivi;
        if (suivi != null) {
            animalField.setValue(suivi.getId_betail() + "");
            dateField.setValue(suivi.getDate_suivi());
            diagnosticField.setText(suivi.getDiagnostic());
            traitementField.setText(suivi.getTraitement());
            veterinarieField.setText(suivi.getVeterinaire());
            observationsField.setText(suivi.getObservations());
        }
    }

    /**
     * Définit le callback à exécuter après la sauvegarde
     */
    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    /**
     * Valide les données du formulaire
     */
    private boolean validateForm() {
        if (animalField.getValue() == null || animalField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un animal");
            return false;
        }

        if (dateField.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner une date");
            return false;
        }

        if (diagnosticField.getText() == null || diagnosticField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez entrer un diagnostic");
            return false;
        }

        return true;
    }

    /**
     * Sauvegarde le suivi
     */
    @FXML
    public void save() {
        if (!validateForm()) return;

        new Thread(() -> {
            try {
                int animalId = Integer.parseInt(animalField.getValue().split(" ")[0]);

                SuiviSante suivi;
                if (currentSuivi != null) {
                    // Modification
                    suivi = new SuiviSante(
                            currentSuivi.getId_suivi(),
                            dateField.getValue(),
                            diagnosticField.getText(),
                            traitementField.getText(),
                            veterinarieField.getText(),
                            observationsField.getText(),
                            animalId
                    );
                    suiviService.modifier(suivi);
                } else {
                    // Création
                    suivi = new SuiviSante(
                            dateField.getValue(),
                            diagnosticField.getText(),
                            traitementField.getText(),
                            veterinarieField.getText(),
                            observationsField.getText(),
                            animalId
                    );
                    suiviService.ajouter(suivi);
                }

                if (onSaveCallback != null) {
                    onSaveCallback.run();
                }

                Platform.runLater(() -> {
                    closeForm();
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Suivi enregistré avec succès");
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'enregistrement : " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Annule l'édition
     */
    @FXML
    public void cancel() {
        closeForm();
    }

    /**
     * Ferme le formulaire
     */
    private void closeForm() {
        Stage stage = (Stage) animalField.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    /**
     * Affiche une alerte
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
