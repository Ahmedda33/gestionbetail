package controllers;

import entities.Betail;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import services.BetailService;
import services.CsvImportService;
import utils.MyDataBase;
import utils.UserSession;
import java.sql.*;
// import services.ExcelExportService;
// import services.PdfExportService;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrôleur pour l'affichage de la liste des animaux en format cartes
 * Gère l'affichage, la recherche, le filtrage et les actions CRUD
 */
public class BetailListController {

    @FXML
    private FlowPane cardContainer;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> filterType;

    @FXML
    private Label statusLabel;

    @FXML
    private CheckBox selectAllCheckbox;

    // Admin-only buttons
    @FXML
    private Button addAnimalButton;

    @FXML
    private Button deleteSelectedButton;

    @FXML
    private Button importButton;

    @FXML
    private MenuButton exportMenuButton;

    private BetailService betailService;
    private List<Betail> allAnimaux;
    private java.util.Set<Integer> selectedAnimalIds = new java.util.HashSet<>();
    private List<BetailCardController> cardControllers = new java.util.ArrayList<>();

    @FXML
    public void initialize() {
        betailService = new BetailService();
        initializeFilters();
        verifyParcelleExists(); // Ensure default parcelle exists for imports
        loadAnimaux();

        // Apply role-based restrictions
        applyRoleRestrictions();
    }

    /**
     * Applique les restrictions basées sur le rôle de l'utilisateur
     */
    private void applyRoleRestrictions() {
        UserSession session = UserSession.getInstance();

        if (session.isAdmin()) {
            // Hide/disable CRUD buttons for admin users (read-only access)
            if (addAnimalButton != null) {
                addAnimalButton.setVisible(false);
                addAnimalButton.setManaged(false);
            }
            if (deleteSelectedButton != null) {
                deleteSelectedButton.setVisible(false);
                deleteSelectedButton.setManaged(false);
            }
            if (importButton != null) {
                importButton.setVisible(false);
                importButton.setManaged(false);
            }
            if (exportMenuButton != null) {
                exportMenuButton.setVisible(false);
                exportMenuButton.setManaged(false);
            }
            if (selectAllCheckbox != null) {
                selectAllCheckbox.setVisible(false);
                selectAllCheckbox.setManaged(false);
            }

            System.out.println("👁️ Mode Administrateur - Accès en lecture seule");
        } else {
            System.out.println("✏️ Mode Utilisateur Normal - Accès complet CRUD");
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
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la vérification des parcelles: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Initialise les filtres
     */
    private void initializeFilters() {
        filterType.getItems().addAll(
                "Tous",
                "Bovin",
                "Ovin",
                "Caprin",
                "Équin",
                "Porcin",
                "Volaille",
                "Poulet",
                "Canard",
                "Oie",
                "Lapin",
                "Alpaca",
                "Mouton",
                "Âne");
        filterType.setValue("Tous");

        // Listener pour les changements de filtre
        filterType.valueProperty().addListener((obs, old, newVal) -> applyFilters());

        // Listener pour la recherche
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
    }

    /**
     * Charge tous les animaux de la base de données
     */
    private void loadAnimaux() {
        new Thread(() -> {
            try {
                allAnimaux = betailService.afficher();
                Platform.runLater(this::displayAnimaux);
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors du chargement des animaux : " + e.getMessage());
                Platform.runLater(() -> {
                    cardContainer.getChildren().clear();
                    Label error = new Label(
                            "⚠️ Impossible de charger les animaux.\n\nVérifiez que MySQL est en cours d'exécution.");
                    error.setStyle("-fx-font-size: 14; -fx-text-fill: #e74c3c; -fx-wrap-text: true;");
                    cardContainer.getChildren().add(error);
                });
            }
        }).start();
    }

    /**
     * Affiche les animaux sous forme de cartes
     */
    private void displayAnimaux() {
        cardContainer.getChildren().clear();
        cardControllers.clear();
        selectedAnimalIds.clear();

        if (allAnimaux == null || allAnimaux.isEmpty()) {
            Label empty = new Label("Aucun animal trouvé");
            empty.setStyle("-fx-font-size: 16; -fx-text-fill: #7f8c8d;");
            cardContainer.getChildren().add(empty);
            statusLabel.setText("Animaux: 0");
            return;
        }

        for (Betail animal : allAnimaux) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_card.fxml"));
                Node card = loader.load();
                BetailCardController cardController = loader.getController();
                cardController.setData(animal, this);
                cardControllers.add(cardController);
                cardContainer.getChildren().add(card);
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement de la carte : " + e.getMessage());
            }
        }

        statusLabel.setText("Animaux: " + allAnimaux.size());
        updateSelectAllCheckbox();
    }

    /**
     * Applique les filtres et la recherche
     */
    private void applyFilters() {
        if (allAnimaux == null)
            return;

        String searchText = searchField.getText().toLowerCase();
        String typeFilter = filterType.getValue();

        List<Betail> filtered = allAnimaux.stream()
                .filter(a -> {
                    boolean matchesType = typeFilter.equals("Tous") || a.getType().equalsIgnoreCase(typeFilter);
                    boolean matchesSearch = searchText.isEmpty() ||
                            a.getType().toLowerCase().contains(searchText) ||
                            a.getRace().toLowerCase().contains(searchText) ||
                            String.valueOf(a.getId_betail()).contains(searchText);
                    return matchesType && matchesSearch;
                })
                .toList();

        cardContainer.getChildren().clear();
        if (filtered.isEmpty()) {
            Label empty = new Label("Aucun animal ne correspond à votre recherche");
            empty.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");
            cardContainer.getChildren().add(empty);
            return;
        }

        for (Betail animal : filtered) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_card.fxml"));
                Node card = loader.load();
                BetailCardController cardController = loader.getController();
                cardController.setData(animal, this);
                cardContainer.getChildren().add(card);
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement de la carte : " + e.getMessage());
            }
        }

        statusLabel.setText("Animaux affichés: " + filtered.size() + " / " + allAnimaux.size());
    }

    /**
     * Ajoute un nouvel animal
     */
    @FXML
    public void addNewAnimal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_form.fxml"));
            Node formNode = loader.load();
            BetailFormController formController = loader.getController();
            formController.setOnSaveCallback(() -> loadAnimaux());

            // Create a proper stage instead of a dialog
            javafx.stage.Stage dialog = new javafx.stage.Stage();
            dialog.setTitle("Ajouter un Animal");
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialog.setScene(new javafx.scene.Scene((javafx.scene.Parent) formNode));
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Rafraîchit la liste des animaux
     */
    public void refreshList() {
        loadAnimaux();
    }

    // ========== Bulk Operations ==========

    /**
     * Ajoute un animal à la sélection
     */
    public void addSelectedAnimal(int animalId) {
        selectedAnimalIds.add(animalId);
        System.out
                .println("✅ Animal ajouté à la sélection: " + animalId + " (Total: " + selectedAnimalIds.size() + ")");
        updateSelectAllCheckbox();
    }

    /**
     * Retire un animal de la sélection
     */
    public void removeSelectedAnimal(int animalId) {
        selectedAnimalIds.remove(animalId);
        System.out
                .println("❌ Animal retiré de la sélection: " + animalId + " (Total: " + selectedAnimalIds.size() + ")");
        updateSelectAllCheckbox();
    }

    /**
     * Met à jour l'état de la checkbox "Select All"
     */
    private void updateSelectAllCheckbox() {
        if (selectAllCheckbox != null && allAnimaux != null) {
            selectAllCheckbox.setSelected(!selectedAnimalIds.isEmpty() &&
                    selectedAnimalIds.size() == allAnimaux.size());
        }
    }

    /**
     * Sélectionne ou désélectionne tous les animaux
     */
    @FXML
    private void toggleSelectAll() {
        boolean selectAll = selectAllCheckbox.isSelected();
        selectedAnimalIds.clear();

        if (selectAll && allAnimaux != null) {
            for (Betail animal : allAnimaux) {
                selectedAnimalIds.add(animal.getId_betail());
            }
        }
        System.out.println("🔄 Select All: " + selectAll + " (Total: " + selectedAnimalIds.size() + ")");

        // Update all card checkboxes
        for (BetailCardController controller : cardControllers) {
            controller.setSelected(selectAll);
        }
    }

    /**
     * Supprime les animaux sélectionnés
     */
    @FXML
    private void deleteSelected() {
        System.out.println("🗑️ Tentative de suppression. Sélectionnés: " + selectedAnimalIds.size());

        if (selectedAnimalIds.isEmpty()) {
            showWarning("Aucun animal sélectionné");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer " + selectedAnimalIds.size() + " animal(aux) ?");
        confirm.setContentText("Cette action est irréversible.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    for (Integer id : selectedAnimalIds) {
                        betailService.supprimer(id);
                        System.out.println("✅ Supprimé ID: " + id);
                    }
                    selectedAnimalIds.clear();
                    refreshList();
                    showSuccess("Animaux supprimés avec succès");
                } catch (SQLException e) {
                    System.err.println("❌ Erreur suppression bulk: " + e.getMessage());
                    showError("Erreur lors de la suppression: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Importe des animaux depuis un fichier CSV
     */
    @FXML
    private void importAnimals() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Importer des animaux depuis CSV");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));

            File file = fileChooser.showOpenDialog(cardContainer.getScene().getWindow());
            if (file == null) {
                return; // User cancelled
            }

            if (!file.exists()) {
                showError("Le fichier n'existe pas: " + file.getName());
                return;
            }

            CsvImportService importService = new CsvImportService();
            List<Betail> importedAnimals = importService.importFromCsv(file);

            if (importedAnimals == null || importedAnimals.isEmpty()) {
                showWarning(
                        "Aucun animal trouvé dans le fichier CSV.\nVérifiez le format (7 colonnes attendues) ou consultez la console pour les erreurs.");
                return;
            }

            // Confirmation
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation d'import");
            confirm.setHeaderText("Importer " + importedAnimals.size() + " animal(aux) ?");
            confirm.setContentText("Les animaux seront ajoutés à la base de données.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    int successCount = 0;
                    int errorCount = 0;
                    StringBuilder errorDetail = new StringBuilder();

                    for (Betail animal : importedAnimals) {
                        try {
                            betailService.ajouter(animal);
                            successCount++;
                        } catch (SQLException e) {
                            errorCount++;
                            errorDetail.append("- ").append(animal.getType()).append(": ").append(e.getMessage())
                                    .append("\n");
                            System.err.println("❌ Erreur import animal: " + e.getMessage());
                        }
                    }
                    refreshList();
                    if (errorCount > 0) {
                        showError(successCount + " animal(aux) importé(s).\n\n" + errorCount + " erreur(s):\n"
                                + errorDetail.toString());
                    } else {
                        showSuccess(successCount + " animal(aux) importé(s) avec succès");
                    }
                }
            });
        } catch (IOException e) {
            showError("Erreur de lecture du fichier: " + e.getMessage());
        } catch (Exception e) {
            showError("Erreur inattendue lors de l'import: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Exporte la liste des animaux en PDF
     */
    @FXML
    private void exportToPdf() {
        showWarning("Export PDF temporairement désactivé - en cours de configuration");
        /*
         * Temporarily disabled - dependency issue
         * if (allAnimaux == null || allAnimaux.isEmpty()) {
         * showWarning("Aucun animal à exporter");
         * return;
         * }
         * 
         * FileChooser fileChooser = new FileChooser();
         * fileChooser.setTitle("Exporter en PDF");
         * fileChooser.setInitialFileName("animaux_" + java.time.LocalDate.now() +
         * ".pdf");
         * fileChooser.getExtensionFilters().add(
         * new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf")
         * );
         * 
         * File file = fileChooser.showSaveDialog(cardContainer.getScene().getWindow());
         * if (file == null) {
         * return;
         * }
         * 
         * try {
         * PdfExportService exportService = new PdfExportService();
         * exportService.exportToPdf(allAnimaux, file);
         * showSuccess("Export PDF réussi: " + file.getName());
         * } catch (Exception e) {
         * showError("Erreur lors de l'export PDF: " + e.getMessage());
         * }
         */
    }

    /**
     * Exporte la liste des animaux en Excel
     */
    @FXML
    private void exportToExcel() {
        showWarning("Export Excel temporairement désactivé - en cours de configuration");
        /*
         * Temporarily disabled - dependency issue
         * if (allAnimaux == null || allAnimaux.isEmpty()) {
         * showWarning("Aucun animal à exporter");
         * return;
         * }
         * 
         * FileChooser fileChooser = new FileChooser();
         * fileChooser.setTitle("Exporter en Excel");
         * fileChooser.setInitialFileName("animaux_" + java.time.LocalDate.now() +
         * ".xlsx");
         * fileChooser.getExtensionFilters().add(
         * new FileChooser.ExtensionFilter("Fichiers Excel", "*.xlsx")
         * );
         * 
         * File file = fileChooser.showSaveDialog(cardContainer.getScene().getWindow());
         * if (file == null) {
         * return;
         * }
         * 
         * try {
         * ExcelExportService exportService = new ExcelExportService();
         * exportService.exportToExcel(allAnimaux, file);
         * showSuccess("Export Excel réussi: " + file.getName());
         * } catch (Exception e) {
         * showError("Erreur lors de l'export Excel: " + e.getMessage());
         * }
         */
    }

    // ========== Helper Methods ==========

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
