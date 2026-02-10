package controllers;

import entities.Betail;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.BetailService;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Contrôleur pour le formulaire d'ajout/modification d'un animal
 * Gère la validation et la sauvegarde des données
 */
public class BetailFormController {

    @FXML
    private ComboBox<String> typeField;

    @FXML
    private ComboBox<String> sexeField;

    @FXML
    private TextField raceField;

    @FXML
    private Spinner<Integer> ageField;

    @FXML
    private TextField poidsField;

    @FXML
    private ComboBox<String> etatSanteField;

    @FXML
    private DatePicker dateField;

    @FXML
    private Spinner<Integer> parcelleField;

    private BetailService betailService;
    private Betail currentAnimal;
    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        betailService = new BetailService();
        initializeSpinners();
        initializeComboBoxes();
        dateField.setValue(LocalDate.now());
    }

    /**
     * Initialise les ComboBoxes avec leurs valeurs
     */
    private void initializeComboBoxes() {
        // Types d'animaux agricoles (Troupeaux)
        typeField.getItems().addAll(
            "Bovin",      // Cattle
            "Ovin",       // Sheep
            "Caprin",     // Goat
            "Équin",      // Horse
            "Porcin",     // Pig
            "Volaille",   // Poultry
            "Canard",     // Duck
            "Oie",        // Goose
            "Lapin",      // Rabbit
            "Alpaca",     // Alpaca
            "Mouton",     // Ram
            "Âne"         // Donkey
        );
        sexeField.getItems().addAll("Mâle", "Femelle");
        etatSanteField.getItems().addAll("Excellent", "Bon", "Moyen", "Mauvais");
    }

    /**
     * Initialise les spinners
     */
    private void initializeSpinners() {
        ageField.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 50, 1));
        parcelleField.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
    }

    /**
     * Définit l'animal à éditer (null pour un nouvel animal)
     */
    public void setAnimal(Betail animal) {
        this.currentAnimal = animal;
        if (animal != null) {
            typeField.setValue(animal.getType());
            sexeField.setValue(animal.getSexe());
            raceField.setText(animal.getRace());
            ageField.getValueFactory().setValue(animal.getAge());
            poidsField.setText(String.valueOf(animal.getPoids()));
            etatSanteField.setValue(animal.getEtat_sante());
            dateField.setValue(animal.getDate_acquisition());
            parcelleField.getValueFactory().setValue(animal.getParcelle_id());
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
        if (typeField.getValue() == null || typeField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un type d'animal");
            return false;
        }

        if (sexeField.getValue() == null || sexeField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un sexe");
            return false;
        }

        if (raceField.getText() == null || raceField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez entrer une race");
            return false;
        }

        try {
            Double.parseDouble(poidsField.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Le poids doit être un nombre");
            return false;
        }

        if (etatSanteField.getValue() == null || etatSanteField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un état de santé");
            return false;
        }

        if (dateField.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner une date");
            return false;
        }

        return true;
    }

    /**
     * Sauvegarde l'animal
     */
    @FXML
    public void save() {
        if (!validateForm()) return;

        new Thread(() -> {
            try {
                double poids = Double.parseDouble(poidsField.getText());
                int age = ageField.getValue();
                int parcelle = parcelleField.getValue();

                Betail animal;
                if (currentAnimal != null) {
                    // Modification
                    animal = new Betail(
                            currentAnimal.getId_betail(),
                            typeField.getValue(),
                            sexeField.getValue(),
                            raceField.getText(),
                            age,
                            poids,
                            etatSanteField.getValue(),
                            dateField.getValue(),
                            parcelle
                    );
                    betailService.modifier(animal);
                } else {
                    // Création
                    animal = new Betail(
                            typeField.getValue(),
                            sexeField.getValue(),
                            raceField.getText(),
                            age,
                            poids,
                            etatSanteField.getValue(),
                            dateField.getValue(),
                            parcelle
                    );
                    betailService.ajouter(animal);
                }

                if (onSaveCallback != null) {
                    onSaveCallback.run();
                }

                Platform.runLater(() -> {
                    closeForm();
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Animal enregistré avec succès");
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
        Stage stage = (Stage) typeField.getScene().getWindow();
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
