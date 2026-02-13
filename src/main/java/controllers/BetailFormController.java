package controllers;

import entities.Betail;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.BetailService;
import utils.DialogUtils;
import utils.MyDataBase;
import utils.UserSession;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    private ComboBox<ParcelleItem> parcelleField;

    @FXML
    private Label formTitle;

    @FXML
    private Button saveButton;

    private BetailService betailService;
    private Betail currentAnimal;
    private Runnable onSaveCallback;
    private java.util.Map<String, java.util.List<String>> racesParType;
    private java.util.Map<String, String> typeTooltips;
    private java.util.Map<String, String> raceTooltips;

    @FXML
    public void initialize() {
        betailService = new BetailService();
        initializeRacesMap();
        initializeTooltips();
        initializeSpinners();
        initializeComboBoxes();
        initializeTypeListener();
        setupWeightFieldValidation();

        verifyParcelleExists(); // Assurer qu'il y a au moins une parcelle
        loadParcelles();
        dateField.setValue(LocalDate.now());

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
            typeField.setDisable(true);
            raceField.setDisable(true);
            sexeField.setDisable(true);
            ageField.setDisable(true);
            poidsField.setDisable(true);
            etatSanteField.setDisable(true);
            dateField.setDisable(true);
            parcelleField.setDisable(true);

            // Hide save button for admin users
            if (saveButton != null) {
                saveButton.setVisible(false);
                saveButton.setManaged(false);
            }

            // Update form title to indicate read-only mode
            if (formTitle != null && currentAnimal != null) {
                formTitle.setText("Consulter Animal (Lecture seule)");
            }

            System.out.println("🔒 Mode Lecture Seule - Formulaire désactivé pour administrateur");
        }
    }

    /**
     * Vérifie si une parcelle existe, sinon en crée une par défaut
     */
    private void verifyParcelleExists() {
        new Thread(() -> {
            Connection conn = MyDataBase.getInstance().getConnection();
            try {
                // Vérifier le nombre
                String countQuery = "SELECT COUNT(*) FROM parcelle";
                try (Statement st = conn.createStatement();
                        ResultSet rs = st.executeQuery(countQuery)) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return; // Des parcelles existent déjà
                    }
                }

                // Créer une parcelle par défaut
                String insertQuery = "INSERT INTO parcelle (numero_parcelle, surface, localisation) VALUES (?, ?, ?)";
                try (PreparedStatement pst = conn.prepareStatement(insertQuery)) {
                    pst.setString(1, "P1");
                    pst.setDouble(2, 100.0);
                    pst.setString(3, "Principale");
                    pst.executeUpdate();
                    System.out.println("✅ Parcelle par défaut créée (P1)");

                    // Recharger la liste sur le thread JavaFX
                    Platform.runLater(this::loadParcelles);
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la vérification des parcelles: " + e.getMessage());
            }
        }).start();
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
     * Initialise les tooltips pour les types et races d'animaux
     */
    private void initializeTooltips() {
        typeTooltips = new java.util.HashMap<>();
        raceTooltips = new java.util.HashMap<>();

        // Tooltips pour les types d'animaux
        typeTooltips.put("Bovin",
                "Bovins (Vaches/Taureaux)\nPoids: 400-1200 kg\nUsage: Lait, viande\nDurée de vie: 18-22 ans\nCaractéristiques: Ruminants, production laitière ou viande");
        typeTooltips.put("Ovin",
                "Ovins (Moutons)\nPoids: 45-160 kg\nUsage: Laine, viande\nDurée de vie: 10-12 ans\nCaractéristiques: Grégaires, production de laine");
        typeTooltips.put("Caprin",
                "Caprins (Chèvres)\nPoids: 20-100 kg\nUsage: Lait, viande\nDurée de vie: 15-18 ans\nCaractéristiques: Agiles, adaptables, lait riche");
        typeTooltips.put("Équin",
                "Équins (Chevaux)\nPoids: 380-1000 kg\nUsage: Travail, sport, loisir\nDurée de vie: 25-30 ans\nCaractéristiques: Force, endurance, intelligence");
        typeTooltips.put("Porcin",
                "Porcins (Porcs)\nPoids: 50-350 kg\nUsage: Viande\nDurée de vie: 15-20 ans\nCaractéristiques: Omnivores, croissance rapide");
        typeTooltips.put("Volaille",
                "Volaille (Poulets/Poules)\nPoids: 1.5-4 kg\nUsage: Œufs, viande\nDurée de vie: 5-10 ans\nCaractéristiques: Production d'œufs, viande");
        typeTooltips.put("Poulet",
                "Poulets\nPoids: 1.5-4 kg\nUsage: Œufs, viande\nDurée de vie: 5-10 ans\nCaractéristiques: Élevage facile, production régulière");
        typeTooltips.put("Canard",
                "Canards\nPoids: 1-4 kg\nUsage: Viande, œufs, foie gras\nDurée de vie: 8-12 ans\nCaractéristiques: Aquatiques, viande savoureuse");
        typeTooltips.put("Oie",
                "Oies\nPoids: 3-10 kg\nUsage: Viande, foie gras, plumes\nDurée de vie: 20-25 ans\nCaractéristiques: Gardiennes naturelles, longévité");
        typeTooltips.put("Lapin",
                "Lapins\nPoids: 1-8 kg\nUsage: Viande, fourrure\nDurée de vie: 8-12 ans\nCaractéristiques: Reproduction rapide, viande maigre");
        typeTooltips.put("Alpaca",
                "Alpagas\nPoids: 55-90 kg\nUsage: Fibre, compagnie\nDurée de vie: 15-20 ans\nCaractéristiques: Fibre douce, tempérament calme");
        typeTooltips.put("Mouton",
                "Moutons\nPoids: 45-160 kg\nUsage: Laine, viande\nDurée de vie: 10-12 ans\nCaractéristiques: Laine de qualité, viande tendre");
        typeTooltips.put("Âne",
                "Ânes\nPoids: 180-480 kg\nUsage: Travail, compagnie\nDurée de vie: 25-30 ans\nCaractéristiques: Robustes, patients, endurants");

        // Tooltips pour les races bovines
        raceTooltips.put("Holstein",
                "Holstein\nOrigine: Pays-Bas\nProduction: Lait (9000+ L/an)\nPoids: 600-700 kg\nTempérament: Docile");
        raceTooltips.put("Charolais",
                "Charolais\nOrigine: France\nProduction: Viande de qualité\nPoids: 700-1200 kg\nTempérament: Calme, robuste");
        raceTooltips.put("Limousin",
                "Limousin\nOrigine: France\nProduction: Viande maigre\nPoids: 650-1100 kg\nTempérament: Docile, rustique");
        raceTooltips.put("Normande",
                "Normande\nOrigine: France\nProduction: Lait et viande\nPoids: 650-850 kg\nTempérament: Polyvalente");
        raceTooltips.put("Blonde d'Aquitaine",
                "Blonde d'Aquitaine\nOrigine: France\nProduction: Viande maigre\nPoids: 800-1300 kg\nTempérament: Calme, musclée");

        // Tooltips pour les races ovines
        raceTooltips.put("Mérinos",
                "Mérinos\nOrigine: Espagne\nProduction: Laine fine\nPoids: 60-90 kg\nTempérament: Grégaire, laine exceptionnelle");
        raceTooltips.put("Suffolk",
                "Suffolk\nOrigine: Angleterre\nProduction: Viande\nPoids: 80-140 kg\nTempérament: Robuste, croissance rapide");

        // Tooltips pour les races caprines
        raceTooltips.put("Alpine",
                "Alpine\nOrigine: Alpes françaises\nProduction: Lait (800 L/an)\nPoids: 55-80 kg\nTempérament: Adaptable, productive");
        raceTooltips.put("Saanen",
                "Saanen\nOrigine: Suisse\nProduction: Lait (900+ L/an)\nPoids: 60-90 kg\nTempérament: Calme, grande productrice");

        // Tooltips pour les races équines
        raceTooltips.put("Pur-sang",
                "Pur-sang\nOrigine: Angleterre\nUsage: Course, sport\nPoids: 450-600 kg\nTempérament: Vif, athlétique");
        raceTooltips.put("Arabe",
                "Arabe\nOrigine: Moyen-Orient\nUsage: Endurance, loisir\nPoids: 360-450 kg\nTempérament: Intelligent, endurant");
        raceTooltips.put("Percheron",
                "Percheron\nOrigine: France\nUsage: Trait, travail\nPoids: 850-1200 kg\nTempérament: Puissant, docile");

        // Tooltips pour les races porcines
        raceTooltips.put("Duroc",
                "Duroc\nOrigine: États-Unis\nProduction: Viande marbrée\nPoids: 200-400 kg\nTempérament: Calme, croissance rapide");
        raceTooltips.put("Large White",
                "Large White\nOrigine: Angleterre\nProduction: Viande maigre\nPoids: 250-380 kg\nTempérament: Prolifique, rustique");

        // Tooltips pour les races de volaille
        raceTooltips.put("Leghorn",
                "Leghorn\nOrigine: Italie\nProduction: Œufs (280-320/an)\nPoids: 2-2.5 kg\nTempérament: Active, pondeuse excellente");
        raceTooltips.put("Rhode Island Red",
                "Rhode Island Red\nOrigine: États-Unis\nProduction: Œufs et viande\nPoids: 2.5-3.5 kg\nTempérament: Rustique, polyvalente");

        // Appliquer le tooltip au ComboBox Type
        typeField.setTooltip(new Tooltip("Sélectionnez le type d'animal\nSurvol pour plus d'infos"));

        // Listener pour mettre à jour le tooltip du type
        typeField.setOnMouseEntered(e -> {
            String selectedType = typeField.getValue();
            if (selectedType != null && typeTooltips.containsKey(selectedType)) {
                typeField.setTooltip(new Tooltip(typeTooltips.get(selectedType)));
            }
        });

        // Appliquer le tooltip au ComboBox Race
        raceField.setTooltip(new Tooltip("Sélectionnez d'abord un type d'animal"));

        // Listener pour mettre à jour le tooltip de la race
        raceField.setOnMouseEntered(e -> {
            String selectedRace = raceField.getValue();
            if (selectedRace != null && raceTooltips.containsKey(selectedRace)) {
                raceField.setTooltip(new Tooltip(raceTooltips.get(selectedRace)));
            }
        });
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
    }

    /**
     * Charge les parcelles depuis la base de données
     */
    private void loadParcelles() {
        new Thread(() -> {
            try {
                List<ParcelleItem> parcelles = fetchParcellesFromDatabase();
                Platform.runLater(() -> {
                    parcelleField.getItems().clear();
                    parcelleField.getItems().addAll(parcelles);
                });
            } catch (SQLException e) {
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Impossible de charger les parcelles: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Récupère les parcelles depuis la base de données
     */
    private List<ParcelleItem> fetchParcellesFromDatabase() throws SQLException {
        List<ParcelleItem> parcelles = new ArrayList<>();
        String query = "SELECT id_parcelle, numero_parcelle, surface, localisation FROM parcelle ORDER BY numero_parcelle";

        Connection conn = MyDataBase.getInstance().getConnection();
        try (PreparedStatement pst = conn.prepareStatement(query);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_parcelle");
                String numero = rs.getString("numero_parcelle");
                double surface = rs.getDouble("surface");
                String localisation = rs.getString("localisation");
                parcelles.add(new ParcelleItem(id, numero, surface, localisation));
            }
        }
        return parcelles;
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
            formTitle.setText("Modifier Animal");
            typeField.setValue(animal.getType());
            updateRaceDropdown(animal.getType());
            raceField.setValue(animal.getRace());
            sexeField.setValue(animal.getSexe());
            ageField.getValueFactory().setValue(animal.getAge());
            poidsField.setText(String.valueOf(animal.getPoids()));
            etatSanteField.setValue(animal.getEtat_sante());
            dateField.setValue(animal.getDate_acquisition());

            // Sélectionner la parcelle correspondante dans le ComboBox
            int parcelleId = animal.getParcelle_id();
            for (ParcelleItem item : parcelleField.getItems()) {
                if (item.getId() == parcelleId) {
                    parcelleField.setValue(item);
                    break;
                }
            }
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

        // Validation de la parcelle - TEMPORAIREMENT DÉSACTIVÉE
        // if (parcelleField.getValue() == null) {
        // showAlert(Alert.AlertType.WARNING, "Validation", "Veuillez sélectionner une
        // parcelle");
        // return false;
        // }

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

                // Récupérer l'ID de la parcelle
                int parcelle;
                ParcelleItem selectedParcelle = parcelleField.getValue();

                if (selectedParcelle != null) {
                    parcelle = selectedParcelle.getId();
                } else if (!parcelleField.getItems().isEmpty()) {
                    // Si aucune sélection, prendre la première disponible
                    parcelle = parcelleField.getItems().get(0).getId();
                    System.out.println("⚠️ Utilisation de la première parcelle disponible (ID=" + parcelle + ")");
                } else {
                    // Fallback ultime (ne devrait pas arriver grâce à verifyParcelleExists)
                    parcelle = 1;
                    System.out.println("⚠️ Fallback sur parcelle ID=1 forcée");
                }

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
                    DialogUtils.showSuccess(
                            currentAnimal != null ? "Animal modifié avec succès ✅" : "Animal ajouté avec succès ✅");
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
        Stage stage = (Stage) typeField.getScene().getWindow();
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

    /**
     * Classe interne pour représenter une parcelle dans le ComboBox
     */
    private static class ParcelleItem {
        private final int id;
        private final String nom;
        private final double surface;
        private final String localisation;

        public ParcelleItem(int id, String nom, double surface, String localisation) {
            this.id = id;
            this.nom = nom;
            this.surface = surface;
            this.localisation = localisation;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return nom + " - " + localisation + " (" + surface + " ha)";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            ParcelleItem that = (ParcelleItem) o;
            return id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }
}
