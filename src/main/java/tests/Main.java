package tests;

import entities.Betail;
import entities.SuiviSante;
import services.BetailService;
import services.SuiviSanteService;
import utils.MyDataBase;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            // Connexion
            MyDataBase.getInstance().getConnection();

            // Services
            BetailService bs = new BetailService();
            SuiviSanteService ss = new SuiviSanteService();

            // 1. Ajouter 2 animaux
            Betail a1 = new Betail("Bovin", "Femelle", "Charolaise", 3, 450.5, "Excellent", LocalDate.now(), 1);
            Betail a2 = new Betail("Ovin", "Mâle", "Mérinos", 2, 65.8, "Bon", LocalDate.now(), 2);
            bs.ajouter(a1);
            bs.ajouter(a2);
            System.out.println("2 animaux ajoutés");

            // 2. Modifier le premier animal
            List<Betail> animaux = bs.afficher();
            if (!animaux.isEmpty()) {
                Betail aModifier = animaux.get(0);
                aModifier.setPoids(480.0);
                aModifier.setAge(4);
                aModifier.setEtat_sante("Très bon");
                bs.modifier(aModifier);
                System.out.println("Animal 1 modifié");
            }

            // 3. Ajouter suivis
            int id1 = bs.afficher().get(0).getId_betail();
            int id2 = bs.afficher().get(1).getId_betail();

            SuiviSante s1 = new SuiviSante(LocalDate.now(), "Vaccination", "Vaccin", "Dr. Martin", "OK", id1);
            SuiviSante s2 = new SuiviSante(LocalDate.now(), "Contrôle", "Nettoyage", "Dr. Martin", "OK", id1);
            SuiviSante s3 = new SuiviSante(LocalDate.now(), "Blessure", "Traitement", "Dr. Dupont", "OK", id2);

            ss.ajouter(s1);
            ss.ajouter(s2);
            ss.ajouter(s3);
            System.out.println("3 suivis ajoutés");

            // 4. Modifier un suivi
            List<SuiviSante> suivis = ss.afficher();
            if (!suivis.isEmpty()) {
                SuiviSante sModifier = suivis.get(0);
                sModifier.setDiagnostic("Vaccination complète");
                sModifier.setObservations("Nécessite rappel dans 6 mois");
                ss.modifier(sModifier);
                System.out.println("Suivi 1 modifié");
            }

            // 5. Avant suppression
            System.out.println("Avant: " + bs.afficher().size() + " animaux, " + ss.afficher().size() + " suivis");

            // 6. Supprimer animal 1
            bs.supprimer(id1);
            System.out.println("Animal 1 supprimé");

            // 7. Après suppression
            System.out.println("Après: " + bs.afficher().size() + " animaux, " + ss.afficher().size() + " suivis");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}