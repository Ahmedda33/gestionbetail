package controllers;

import entities.SuiviSante;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import services.SuiviSanteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrôleur pour l'affichage de la liste des suivis de santé
 * Affiche les suivis sous forme de cartes/lignes
 */
public class SuiviSanteListController {

    @FXML
    private VBox listContainer;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> filterVeterinaire;

    @FXML
    private Label statusLabel;

    private SuiviSanteService suiviService;
    private List<SuiviSante> allSuivis;

    @FXML
    public void initialize() {
        suiviService = new SuiviSanteService();
        initializeFilters();
        loadSuivis();
    }

    /**
     * Initialise les filtres
     */
    private void initializeFilters() {
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
    }

    /**
     * Charge tous les suivis de la base de données
     */
    private void loadSuivis() {
        new Thread(() -> {
            try {
                allSuivis = suiviService.afficher();
                Platform.runLater(this::displaySuivis);
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors du chargement des suivis : " + e.getMessage());
                Platform.runLater(() -> {
                    listContainer.getChildren().clear();
                    Label error = new Label(
                            "⚠️ Impossible de charger les suivis.\n\nVérifiez que MySQL est en cours d'exécution.");
                    error.setStyle("-fx-font-size: 14; -fx-text-fill: #e74c3c; -fx-wrap-text: true;");
                    listContainer.getChildren().add(error);
                });
            }
        }).start();
    }

    /**
     * Affiche les suivis sous forme de cartes
     */
    private void displaySuivis() {
        listContainer.getChildren().clear();
        if (allSuivis == null || allSuivis.isEmpty()) {
            Label empty = new Label("Aucun suivi trouvé");
            empty.setStyle("-fx-font-size: 16; -fx-text-fill: #7f8c8d;");
            listContainer.getChildren().add(empty);
            statusLabel.setText("Suivis: 0");
            return;
        }

        for (SuiviSante suivi : allSuivis) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_card.fxml"));
                Node card = loader.load();
                SuiviSanteCardController cardController = loader.getController();
                cardController.setData(suivi, this);
                listContainer.getChildren().add(card);
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement de la carte : " + e.getMessage());
            }
        }

        statusLabel.setText("Suivis: " + allSuivis.size());
    }

    /**
     * Applique les filtres et la recherche
     */
    private void applyFilters() {
        if (allSuivis == null)
            return;

        String searchText = searchField.getText().toLowerCase();

        List<SuiviSante> filtered = allSuivis.stream()
                .filter(s -> {
                    boolean matchesSearch = searchText.isEmpty() ||
                            s.getDiagnostic().toLowerCase().contains(searchText) ||
                            s.getVeterinaire().toLowerCase().contains(searchText) ||
                            String.valueOf(s.getId_betail()).contains(searchText);
                    return matchesSearch;
                })
                .toList();

        listContainer.getChildren().clear();
        if (filtered.isEmpty()) {
            Label empty = new Label("Aucun suivi ne correspond à votre recherche");
            empty.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");
            listContainer.getChildren().add(empty);
            return;
        }

        for (SuiviSante suivi : filtered) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_card.fxml"));
                Node card = loader.load();
                SuiviSanteCardController cardController = loader.getController();
                cardController.setData(suivi, this);
                listContainer.getChildren().add(card);
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement de la carte : " + e.getMessage());
            }
        }

        statusLabel.setText("Suivis affichés: " + filtered.size() + " / " + allSuivis.size());
    }

    /**
     * Ajoute un nouveau suivi
     */
    @FXML
    public void addNewSuivi() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_form.fxml"));
            Node formNode = loader.load();
            SuiviSanteFormController formController = loader.getController();
            formController.setOnSaveCallback(() -> loadSuivis());

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Ajouter un Suivi de Santé");
            dialog.getDialogPane().setContent(formNode);
            dialog.getDialogPane().getButtonTypes().clear();
            dialog.setWidth(700);
            dialog.setHeight(600);
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

    /**
     * Rafraîchit la liste des suivis
     */
    public void refreshList() {
        loadSuivis();
    }
}
