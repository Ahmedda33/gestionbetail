package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * Contrôleur principal de l'application
 * Gère la navigation entre les différentes vues
 */
public class MainController {

    @FXML
    private StackPane mainContent;

    private BetailListController betailListController;
    private SuiviSanteListController suiviListController;

    @FXML
    public void initialize() {
        try {
            // Charger la vue Betail par défaut
            showBetailView();
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de la vue : " + e.getMessage());
        }
    }

    /**
     * Affiche la liste des animaux
     */
    @FXML
    public void showBetailView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/betail_list.fxml"));
        Node betailView = loader.load();
        betailListController = loader.getController();
        mainContent.getChildren().clear();
        mainContent.getChildren().add(betailView);
    }

    /**
     * Affiche la liste des suivis de santé
     */
    @FXML
    public void showSuiviView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/suivi_list.fxml"));
        Node suiviView = loader.load();
        suiviListController = loader.getController();
        mainContent.getChildren().clear();
        mainContent.getChildren().add(suiviView);
    }

    /**
     * Affiche les paramètres
     */
    @FXML
    public void showSettings() {
        System.out.println("Paramètres - En développement");
    }
}
