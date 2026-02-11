package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * Contrôleur principal de l'application
 * Gère la navigation entre les différentes sections via la sidebar
 */
public class MainController {

    @FXML
    private StackPane mainContent;

    @FXML
    private VBox dashboardView;

    @FXML
    private VBox betailMenuView;

    @FXML
    private VBox placeholderView;

    @FXML
    private Label placeholderIcon;

    @FXML
    private Label placeholderTitle;

    // Menu items
    @FXML
    private HBox dashboardMenuItem;

    @FXML
    private HBox usersMenuItem;

    @FXML
    private HBox culturesMenuItem;

    @FXML
    private HBox stockMenuItem;

    @FXML
    private HBox irrigationMenuItem;

    @FXML
    private HBox betailMenuItem;

    @FXML
    private HBox equipmentMenuItem;

    @FXML
    public void initialize() {
        // Dashboard est affiché par défaut
        setActiveMenuItem(dashboardMenuItem);
    }

    /**
     * Affiche le dashboard
     */
    @FXML
    public void showDashboard() {
        hideAllViews();
        dashboardView.setVisible(true);
        dashboardView.setManaged(true);
        setActiveMenuItem(dashboardMenuItem);
    }

    /**
     * Affiche le menu Bétail avec les cartes Animaux et Suivi Santé
     */
    @FXML
    public void showBetailMenu() {
        hideAllViews();
        betailMenuView.setVisible(true);
        betailMenuView.setManaged(true);
        setActiveMenuItem(betailMenuItem);
    }

    /**
     * Affiche la liste des animaux
     */
    @FXML
    public void showBetailList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_list.fxml"));
            Node betailView = loader.load();

            hideAllViews();
            mainContent.getChildren().add(betailView);
            setActiveMenuItem(betailMenuItem);
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la vue Bétail : " + e.getMessage());
        }
    }

    /**
     * Affiche la liste des suivis de santé
     */
    @FXML
    public void showSuiviList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_list.fxml"));
            Node suiviView = loader.load();

            hideAllViews();
            mainContent.getChildren().add(suiviView);
            setActiveMenuItem(betailMenuItem);
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la vue Suivi : " + e.getMessage());
        }
    }

    /**
     * Affiche la vue Utilisateurs (placeholder)
     */
    @FXML
    public void showUsersView() {
        showPlaceholder("👥", "Gestion des Utilisateurs");
        setActiveMenuItem(usersMenuItem);
    }

    /**
     * Affiche la vue Cultures (placeholder)
     */
    @FXML
    public void showCulturesView() {
        showPlaceholder("🌾", "Gestion des Cultures");
        setActiveMenuItem(culturesMenuItem);
    }

    /**
     * Affiche la vue Stock (placeholder)
     */
    @FXML
    public void showStockView() {
        showPlaceholder("📦", "Gestion du Stock");
        setActiveMenuItem(stockMenuItem);
    }

    /**
     * Affiche la vue Irrigation (placeholder)
     */
    @FXML
    public void showIrrigationView() {
        showPlaceholder("💧", "Gestion de l'Irrigation");
        setActiveMenuItem(irrigationMenuItem);
    }

    /**
     * Affiche la vue Équipement (placeholder)
     */
    @FXML
    public void showEquipmentView() {
        showPlaceholder("🚜", "Gestion de l'Équipement");
        setActiveMenuItem(equipmentMenuItem);
    }

    /**
     * Affiche une vue placeholder pour les sections non implémentées
     */
    private void showPlaceholder(String icon, String title) {
        hideAllViews();
        placeholderIcon.setText(icon);
        placeholderTitle.setText(title);
        placeholderView.setVisible(true);
        placeholderView.setManaged(true);
    }

    /**
     * Cache toutes les vues
     */
    private void hideAllViews() {
        // Cacher les vues par défaut
        dashboardView.setVisible(false);
        dashboardView.setManaged(false);
        betailMenuView.setVisible(false);
        betailMenuView.setManaged(false);
        placeholderView.setVisible(false);
        placeholderView.setManaged(false);

        // Retirer les vues dynamiques (Betail list, Suivi list)
        mainContent.getChildren()
                .removeIf(node -> node != dashboardView && node != betailMenuView && node != placeholderView);
    }

    /**
     * Met à jour l'état actif du menu
     */
    private void setActiveMenuItem(HBox activeItem) {
        // Réinitialiser tous les items
        String defaultStyle = "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left;";
        String activeStyle = "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left; -fx-background-color: #4caf50; -fx-background-radius: 5;";

        dashboardMenuItem.setStyle(defaultStyle);
        usersMenuItem.setStyle(defaultStyle);
        culturesMenuItem.setStyle(defaultStyle);
        stockMenuItem.setStyle(defaultStyle);
        irrigationMenuItem.setStyle(defaultStyle);
        betailMenuItem.setStyle(defaultStyle);
        equipmentMenuItem.setStyle(defaultStyle);

        // Activer l'item sélectionné
        activeItem.setStyle(activeStyle);
    }
}
