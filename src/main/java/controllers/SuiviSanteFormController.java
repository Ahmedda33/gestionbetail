package controllers;

import entities.Betail;
import entities.SuiviSante;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.BetailService;
import services.SuiviSanteService;
import utils.DialogUtils;
import utils.UserSession;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour le formulaire d'ajout/modification d'un suivi de santé
 * Gère la validation et la sauvegarde des données
 */
public class SuiviSanteFormController {

    @FXML
    private ComboBox<String> troupeauField;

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

    @FXML
    private Label formTitle;

    @FXML
    private Button saveButton;

    private SuiviSanteService suiviService;
    private BetailService betailService;
    private SuiviSante currentSuivi;
    private Runnable onSaveCallback;
    private java.util.List<Betail> allAnimaux;
    private java.util.Map<String, java.util.List<Betail>> animalsByType;

    @FXML
    public void initialize() {
        suiviService = new SuiviSanteService();
        betailService = new BetailService();
        animalsByType = new java.util.HashMap<>();
        dateField.setValue(LocalDate.now());
        loadAnimaux();
        initializeTroupeauListener();

        // Apply role-based restrictions
        applyRoleRestrictions();
    }

    /**
     * Applique les restrictions basées sur le rôle de l'utilisateur
     */
    private void applyRoleRestrictions() {
        UserSession session = UserSession.getInstance();

        if (session.isAdmin()) {
            // Disable all form fields for admin users (read-only mode)
            troupeauField.setDisable(true);
            animalField.setDisable(true);
            dateField.setDisable(true);
            diagnosticField.setDisable(true);
            traitementField.setDisable(true);
            veterinarieField.setDisable(true);
            observationsField.setDisable(true);

            // Hide save button for admin users
            if (saveButton != null) {
                saveButton.setVisible(false);
                saveButton.setManaged(false);
            }

            // Update form title to indicate read-only mode
            if (formTitle != null && currentSuivi != null) {
                formTitle.setText("🔒 Consulter Suivi (Lecture seule)");
            }

            System.out.println("🔒 Mode Lecture Seule - Formulaire suivi désactivé pour administrateur");
        }
    }

    /**
     * Charge la liste des animaux et les groupe par type (troupeau)
     */
    private void loadAnimaux() {
        new Thread(() -> {
            try {
                allAnimaux = betailService.afficher();

                // Grouper les animaux par type
                animalsByType.clear();
                for (Betail a : allAnimaux) {
                    String type = a.getType();
                    animalsByType.computeIfAbsent(type, k -> new java.util.ArrayList<>()).add(a);
                }

                // Ajouter les types de troupeaux dans le ComboBox
                Platform.runLater(() -> {
                    troupeauField.getItems().clear();
                    troupeauField.getItems().addAll(animalsByType.keySet());
                    troupeauField.getItems().sort(java.util.Comparator.naturalOrder());
                });
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors du chargement des animaux : " + e.getMessage());
            }
        }).start();
    }

    /**
     * Initialise le listener pour le changement de troupeau
     */
    private void initializeTroupeauListener() {
        troupeauField.valueProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                animalField.getItems().clear();
                java.util.List<Betail> animauxDeTroupeau = animalsByType.get(newVal);
                if (animauxDeTroupeau != null) {
                    for (Betail a : animauxDeTroupeau) {
                        // Format: "Type (ID)" - example: "ovin (11)"
                        animalField.getItems().add(a.getType().toLowerCase() + " (" + a.getId_betail() + ")");
                    }
                }
            } else {
                animalField.getItems().clear();
            }
        });
    }

    /**
     * Définit le suivi à éditer (null pour un nouveau suivi)
     */
    public void setSuivi(SuiviSante suivi) {
        this.currentSuivi = suivi;
        if (suivi != null) {
            formTitle.setText("🏥 Modifier Suivi de Santé");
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
     * Pré-sélectionne un animal dans le formulaire
     * 
     * @param animalId L'ID de l'animal à pré-sélectionner
     */
    public void setAnimalId(int animalId) {
        // Attendre que les animaux soient chargés
        new Thread(() -> {
            // Attendre jusqu'à 3 secondes que les animaux soient chargés
            int attempts = 0;
            while (allAnimaux == null && attempts < 30) {
                try {
                    Thread.sleep(100);
                    attempts++;
                } catch (InterruptedException e) {
                    break;
                }
            }

            if (allAnimaux != null) {
                // Trouver l'animal correspondant
                for (Betail animal : allAnimaux) {
                    if (animal.getId_betail() == animalId) {
                        Platform.runLater(() -> {
                            // Sélectionner le type de troupeau
                            troupeauField.setValue(animal.getType());
                            // Sélectionner l'animal
                            String animalValue = animal.getType().toLowerCase() + " (" + animal.getId_betail() + ")";
                            animalField.setValue(animalValue);
                        });
                        break;
                    }
                }
            }
        }).start();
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
        if (!validateForm())
            return;

        new Thread(() -> {
            try {
                // Extraire l'ID de la chaîne "type (ID)"
                String animalValue = animalField.getValue();
                String idStr = animalValue.substring(animalValue.lastIndexOf("(") + 1, animalValue.lastIndexOf(")"));
                int animalId = Integer.parseInt(idStr);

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
                            animalId);
                    suiviService.modifier(suivi);
                } else {
                    // Création
                    suivi = new SuiviSante(
                            dateField.getValue(),
                            diagnosticField.getText(),
                            traitementField.getText(),
                            veterinarieField.getText(),
                            observationsField.getText(),
                            animalId);
                    suiviService.ajouter(suivi);
                }

                if (onSaveCallback != null) {
                    onSaveCallback.run();
                }

                Platform.runLater(() -> {
                    closeForm();
                    DialogUtils.showSuccess(
                            currentSuivi != null ? "Suivi modifié avec succès ✅" : "Suivi ajouté avec succès ✅");
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    DialogUtils.showError("Erreur lors de l'enregistrement : " + e.getMessage());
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
     * Affiche une alerte stylisée pour la validation (control saisie)
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        if (type == Alert.AlertType.WARNING) {
            DialogUtils.showWarning(message);
        } else if (type == Alert.AlertType.ERROR) {
            DialogUtils.showError(message);
        } else {
            DialogUtils.showSuccess(message);
        }
    }
}
