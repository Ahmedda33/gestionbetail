package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import utils.UserSession;

/**
 * Contrôleur pour l'écran de sélection de rôle
 * Permet à l'utilisateur de choisir entre Admin et Utilisateur Normal
 */
public class RoleSelectionController {

    /**
     * Gère la sélection du rôle Administrateur
     */
    @FXML
    public void handleAdminSelection() {
        // Définir le rôle admin dans la session
        UserSession.getInstance().setRole(UserSession.UserRole.ADMIN);

        // Naviguer vers l'application principale
        loadMainApplication();
    }

    /**
     * Gère la sélection du rôle Utilisateur Normal
     */
    @FXML
    public void handleNormalUserSelection() {
        // Définir le rôle utilisateur normal dans la session
        UserSession.getInstance().setRole(UserSession.UserRole.NORMAL_USER);

        // Naviguer vers l'application principale
        loadMainApplication();
    }

    /**
     * Charge l'application principale après la sélection du rôle
     */
    private void loadMainApplication() {
        try {
            // Charger la vue principale
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
            BorderPane root = loader.load();

            // Obtenir le stage actuel
            Stage currentStage = (Stage) javafx.stage.Stage.getWindows().stream()
                    .filter(window -> window instanceof Stage)
                    .findFirst()
                    .orElse(null);

            if (currentStage == null) {
                System.err.println("❌ Impossible de trouver le stage actuel");
                return;
            }

            // Créer la nouvelle scène
            Scene scene = new Scene(root, 1200, 700);

            // Charger le stylesheet
            String cssResource = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssResource);

            // Mettre à jour la scène
            currentStage.setScene(scene);
            currentStage.setTitle("Gestion Bétail - Système de Gestion des Animaux");

            System.out.println("✅ Navigation vers l'application principale réussie");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du chargement de l'application principale : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
