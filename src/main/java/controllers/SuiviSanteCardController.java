package controllers;

import entities.SuiviSante;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import services.SuiviSanteService;

import java.sql.SQLException;

/**
 * Contrôleur pour une carte individuelle de SuiviSante
 * Affiche les détails d'un suivi et gère les actions (édition, suppression)
 */
public class SuiviSanteCardController {

    @FXML
    private Label animalLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label diagnosticLabel;

    @FXML
    private Label traitementLabel;

    @FXML
    private Label veterinarieLabel;

    @FXML
    private Label observationsLabel;

    @FXML
    private Label statusBadge;

    @FXML
    private Button editBtn;

    @FXML
    private Button deleteBtn;

    private SuiviSante suivi;
    private SuiviSanteListController listController;
    private SuiviSanteService suiviService;

    @FXML
    public void initialize() {
        suiviService = new SuiviSanteService();
    }

    /**
     * Initialise la carte avec les données d'un suivi
     */
    public void setData(SuiviSante suivi, SuiviSanteListController listController) {
        this.suivi = suivi;
        this.listController = listController;

        // Afficher les détails
        animalLabel.setText("Animal #" + suivi.getId_betail());
        dateLabel.setText(suivi.getDate_suivi().toString());
        diagnosticLabel.setText(suivi.getDiagnostic());
        traitementLabel.setText(suivi.getTraitement());
        veterinarieLabel.setText(suivi.getVeterinaire());
        observationsLabel.setText(suivi.getObservations());
        statusBadge.setText("Enregistré");
    }

    /**
     * Édite le suivi
     */
    @FXML
    public void editSuivi() {
        System.out.println("Édition du suivi : " + suivi.getId_suivi());
        // À implémenter avec le formulaire
    }

    /**
     * Supprime le suivi
     */
    @FXML
    public void deleteSuivi() {
        System.out.println("Suppression du suivi : " + suivi.getId_suivi());
        new Thread(() -> {
            try {
                suiviService.supprimer(suivi.getId_suivi());
                if (listController != null) {
                    listController.refreshList();
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
            }
        }).start();
    }

    /**
     * Affiche un menu d'options
     */
    @FXML
    public void showMenu() {
        System.out.println("Menu pour le suivi : " + suivi.getId_suivi());
    }
}
