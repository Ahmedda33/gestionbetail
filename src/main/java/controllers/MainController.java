package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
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
    private Button themeToggle;

    @FXML
    private VBox sidebar;

    @FXML
    private VBox logoSection;

    @FXML
    private VBox footerSection;

    private boolean isDarkMode = false;

    @FXML
    public void initialize() {
        // Dashboard est affiché par défaut
        setActiveMenuItem(dashboardMenuItem);
        // Charger le thème sauvegardé
        loadThemePreference();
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

    /**
     * Bascule entre le mode clair et le mode sombre
     */
    @FXML
    public void toggleTheme() {
        isDarkMode = !isDarkMode;
        applyTheme();
        saveThemePreference();
    }

    /**
     * Applique le thème actuel à l'application
     */
    private void applyTheme() {
        javafx.scene.Scene scene = mainContent.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            if (isDarkMode) {
                scene.getStylesheets().add(getClass().getResource("/css/styles-dark.css").toExternalForm());
                themeToggle.setText("☾ Mode Sombre");
                // Sidebar dark mode
                updateSidebarForDarkMode(true);
                updateSidebarColors(true);
            } else {
                scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
                themeToggle.setText("☀ Mode Clair");
                // Sidebar light mode (green)
                updateSidebarForDarkMode(false);
                updateSidebarColors(false);
            }
        }
    }

    /**
     * Met à jour les couleurs de la sidebar selon le thème
     */
    private void updateSidebarForDarkMode(boolean dark) {
        String defaultStyle = dark
                ? "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left;"
                : "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left;";
        String activeStyle = dark
                ? "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left; -fx-background-color: #007acc; -fx-background-radius: 5;"
                : "-fx-padding: 12 15; -fx-spacing: 10; -fx-cursor: hand; -fx-alignment: center-left; -fx-background-color: #4caf50; -fx-background-radius: 5;";

        // Réappliquer le style actif
        HBox activeItem = getActiveMenuItem();
        if (activeItem != null) {
            dashboardMenuItem.setStyle(defaultStyle);
            usersMenuItem.setStyle(defaultStyle);
            culturesMenuItem.setStyle(defaultStyle);
            stockMenuItem.setStyle(defaultStyle);
            irrigationMenuItem.setStyle(defaultStyle);
            betailMenuItem.setStyle(defaultStyle);
            equipmentMenuItem.setStyle(defaultStyle);
            activeItem.setStyle(activeStyle);
        }
    }

    /**
     * Retourne l'item de menu actuellement actif
     */
    private HBox getActiveMenuItem() {
        if (dashboardView.isVisible())
            return dashboardMenuItem;
        if (betailMenuView.isVisible())
            return betailMenuItem;
        // Pour les autres vues, vérifier quel menu a été cliqué en dernier
        return dashboardMenuItem; // Par défaut
    }

    /**
     * Sauvegarde la préférence de thème
     */
    private void saveThemePreference() {
        try {
            java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainController.class);
            prefs.putBoolean("darkMode", isDarkMode);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde du thème : " + e.getMessage());
        }
    }

    /**
     * Charge la préférence de thème sauvegardée
     */
    private void loadThemePreference() {
        try {
            java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainController.class);
            isDarkMode = prefs.getBoolean("darkMode", false);
            // Attendre que la scène soit chargée
            javafx.application.Platform.runLater(() -> applyTheme());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement du thème : " + e.getMessage());
        }
    }

    /**
     * Met à jour les couleurs de la sidebar selon le thème
     */
    private void updateSidebarColors(boolean dark) {
        if (sidebar != null && logoSection != null && footerSection != null) {
            if (dark) {
                // Dark mode colors
                sidebar.setStyle("-fx-background-color: #252526; -fx-pref-width: 220; -fx-spacing: 0;");
                logoSection.setStyle(
                        "-fx-background-color: #1e1e1e; -fx-padding: 20 15; -fx-alignment: center; -fx-spacing: 5;");
                footerSection.setStyle(
                        "-fx-padding: 15; -fx-alignment: center; -fx-spacing: 10; -fx-background-color: #1e1e1e; -fx-border-color: #3e3e42; -fx-border-width: 1 0 0 0;");
                themeToggle.setStyle(
                        "-fx-background-color: #3e3e42; -fx-text-fill: #cccccc; -fx-padding: 8 15; -fx-font-size: 11; -fx-cursor: hand; -fx-background-radius: 4;");
            } else {
                // Light mode colors (green theme)
                sidebar.setStyle("-fx-background-color: #2e7d32; -fx-pref-width: 220; -fx-spacing: 0;");
                logoSection.setStyle(
                        "-fx-background-color: #1b5e20; -fx-padding: 20 15; -fx-alignment: center; -fx-spacing: 5;");
                footerSection.setStyle(
                        "-fx-padding: 15; -fx-alignment: center; -fx-spacing: 10; -fx-background-color: #145214; -fx-border-color: #2e7d32; -fx-border-width: 1 0 0 0;");
                themeToggle.setStyle(
                        "-fx-background-color: #1b5e20; -fx-text-fill: white; -fx-padding: 8 15; -fx-font-size: 11; -fx-cursor: hand; -fx-background-radius: 4;");
            }
        }
    }
}
