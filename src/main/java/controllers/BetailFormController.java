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
    private ComboBox<String> raceField;

    @FXML
    private ComboBox<String> sexeField;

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

    @FXML
    private Label formTitle;

    private BetailService betailService;
    private Betail currentAnimal;
    private Runnable onSaveCallback;
    private java.util.Map<String, java.util.List<String>> racesParType;

    @FXML
    public void initialize() {
        betailService = new BetailService();
        initializeRacesMap();
        initializeSpinners();
        initializeComboBoxes();
        initializeTypeListener();
        setupWeightFieldValidation();
        dateField.setValue(LocalDate.now());
    }

    /**
     * Initialise la carte des races par type d'animal
     */
    private void initializeRacesMap() {
        racesParType = new java.util.HashMap<>();

        // Races de Bovin (Cattle)
        racesParType.put("Bovin", java.util.Arrays.asList(
                "Holstein", "Charolais", "Limousin", "Normande", "Blonde d'Aquitaine",
                "Hereford", "Simmental", "Montbéliarde", "Prim'Holstein", "Tarentaise"));

        // Races d'Ovin (Sheep)
        racesParType.put("Ovin", java.util.Arrays.asList(
                "Mérinos", "Berrichon", "Île-de-France", "Charollais", "Dorset",
                "Romney", "Texel", "Lacaune", "Suffolk", "Hampshire"));

        // Races de Caprin (Goat)
        racesParType.put("Caprin", java.util.Arrays.asList(
                "Alpine", "Saanen", "Toggenbourgienne", "Corse", "Pyrénéenne",
                "Rove", "Angora", "Chamoisée", "Boer", "Valais"));

        // Races d'Équin (Horse)
        racesParType.put("Équin", java.util.Arrays.asList(
                "Pur-sang", "Arabe", "Quarter Horse", "Appaloosa", "Frison",
                "Percheron", "Comtois", "Breton", "Anglo-arabe", "Haflinger"));

        // Races de Porcin (Pig)
        racesParType.put("Porcin", java.util.Arrays.asList(
                "Duroc", "Landrace", "Large Black", "Large White", "Gascon",
                "Basque", "Schwäbisch-Hällisches", "Mangalitsa", "Tamworth", "Mulefoot"));

        // Races de Volaille (Poultry/Chicken)
        racesParType.put("Volaille", java.util.Arrays.asList(
                "Leghorn", "Rhode Island Red", "Wyandotte", "Orpington", "Cochinchinoise",
                "Brahma", "Sussex", "Australorp", "Welsummer", "Faverolles"));

        // Races de Poulet (Chicken)
        racesParType.put("Poulet", java.util.Arrays.asList(
                "Leghorn", "Rhode Island Red", "Wyandotte", "Orpington", "Cochinchinoise",
                "Brahma", "Sussex", "Australorp", "Welsummer", "Faverolles"));

        // Races de Canard (Duck)
        racesParType.put("Canard", java.util.Arrays.asList(
                "Pékin", "Khaki Campbell", "Cayuga", "Muscovy", "Call",
                "Rouen", "Runner Indien", "Aylesbury", "Crested", "Sarcelle"));

        // Races d'Oie (Goose)
        racesParType.put("Oie", java.util.Arrays.asList(
                "Toulouse", "Émyde", "Toulouse grise", "Sebastopol", "Pilgrim",
                "Oie de Guinée", "Oie cendrée", "Oie des neiges", "Oie du Canada", "Oie d'Égypte"));

        // Races de Lapin (Rabbit)
        racesParType.put("Lapin", java.util.Arrays.asList(
                "Géant des Flandres", "Fauve de Bourgogne", "Blanc de Hotot", "Chinchilla", "Angora",
                "Rex", "Tampon", "Bélier français", "Argent", "Papillon"));

        // Races d'Alpaca
        racesParType.put("Alpaca", java.util.Arrays.asList(
                "Huacaya", "Suri", "Blanc", "Noir", "Fauve",
                "Gris", "Marron", "Bicolore", "Tricolore", "Appaloosa"));

        // Races de Mouton (Ram)
        racesParType.put("Mouton", java.util.Arrays.asList(
                "Mérinos", "Dorper", "Kathadin", "Suffolk", "Hampshire",
                "Cheviot", "Cheviot Écossais", "Corriedale", "Targhee", "Polypay"));

        // Races d'Âne (Donkey)
        racesParType.put("Âne", java.util.Arrays.asList(
                "Baudet du Poitou", "Âne gris", "Âne blanc", "Âne noir", "Somali",
                "Catalagnette", "Normand", "Bourguignon", "Aubernois", "Âne miniature"));
    }

    /**
     * Initialise les ComboBoxes avec leurs valeurs
     */
    private void initializeComboBoxes() {
        // Types d'animaux agricoles (Troupeaux)
        typeField.getItems().addAll(
                "Bovin", // Cattle
                "Ovin", // Sheep
                "Caprin", // Goat
                "Équin", // Horse
                "Porcin", // Pig
                "Volaille", // Poultry
                "Poulet", // Chicken (specific)
                "Canard", // Duck
                "Oie", // Goose
                "Lapin", // Rabbit
                "Alpaca", // Alpaca
                "Mouton", // Ram
                "Âne" // Donkey
        );
        sexeField.getItems().addAll("Mâle", "Femelle");
        etatSanteField.getItems().addAll("Excellent", "Bon", "Moyen", "Mauvais");
    }

    /**
     * Initialise le listener pour les changements de type d'animal
     */
    private void initializeTypeListener() {
        typeField.valueProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                updateRaceDropdown(newVal);
            } else {
                raceField.getItems().clear();
            }
        });
    }

    /**
     * Met à jour le dropdown des races selon le type d'animal sélectionné
     */
    private void updateRaceDropdown(String animalType) {
        raceField.getItems().clear();
        java.util.List<String> races = racesParType.get(animalType);
        if (races != null) {
            raceField.getItems().addAll(races);
        }
    }

    /**
     * Initialise les spinners
     */
    private void initializeSpinners() {
        ageField.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 50, 1));
        parcelleField.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
    }

    /**
     * Configure la validation du champ poids pour accepter uniquement des nombres
     * positifs
     */
    private void setupWeightFieldValidation() {
        // Filtre pour accepter uniquement les chiffres et un point décimal
        poidsField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) {
                return change;
            }
            // Accepter uniquement les chiffres et un seul point décimal
            if (newText.matches("\\d*\\.?\\d*")) {
                return change;
            }
            return null; // Rejeter le changement
        }));
    }

    /**
     * Définit l'animal à éditer (null pour un nouvel animal)
     */
    public void setAnimal(Betail animal) {
        this.currentAnimal = animal;
        if (animal != null) {
            formTitle.setText("🐄 Modifier Animal");
            typeField.setValue(animal.getType());
            updateRaceDropdown(animal.getType());
            raceField.setValue(animal.getRace());
            sexeField.setValue(animal.getSexe());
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

        if (raceField.getValue() == null || raceField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner une race");
            return false;
        }

        if (sexeField.getValue() == null || sexeField.getValue().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner un sexe");
            return false;
        }

        // Validation du poids
        if (poidsField.getText() == null || poidsField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez entrer le poids");
            return false;
        }

        try {
            double poids = Double.parseDouble(poidsField.getText());
            if (poids <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Le poids doit être supérieur à 0");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Le poids doit être un nombre valide");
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
        if (!validateForm())
            return;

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
                            raceField.getValue(),
                            age,
                            poids,
                            etatSanteField.getValue(),
                            dateField.getValue(),
                            parcelle);
                    betailService.modifier(animal);
                } else {
                    // Création
                    animal = new Betail(
                            typeField.getValue(),
                            sexeField.getValue(),
                            raceField.getValue(),
                            age,
                            poids,
                            etatSanteField.getValue(),
                            dateField.getValue(),
                            parcelle);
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
