package controllers;

import entities.Betail;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import services.BetailService;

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

    private BetailService betailService;
    private List<Betail> allAnimaux;

    @FXML
    public void initialize() {
        betailService = new BetailService();
        initializeFilters();
        loadAnimaux();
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
                cardContainer.getChildren().add(card);
            } catch (IOException e) {
                System.err.println("❌ Erreur lors du chargement de la carte : " + e.getMessage());
            }
        }

        statusLabel.setText("Animaux: " + allAnimaux.size());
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

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Ajouter un Animal");
            dialog.getDialogPane().setContent(formNode);
            dialog.getDialogPane().getButtonTypes().clear();
            dialog.showAndWait();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

    /**
     * Rafraîchit la liste des animaux
     */
    public void refreshList() {
        loadAnimaux();
    }
}
