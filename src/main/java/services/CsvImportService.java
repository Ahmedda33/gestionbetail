package services;

import entities.Betail;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour l'import d'animaux depuis un fichier CSV
 */
public class CsvImportService {

    /**
     * Importe des animaux depuis un fichier CSV
     * Format attendu: type,sexe,race,age,poids,etat_sante,parcelle_id
     * 
     * @param file Le fichier CSV à importer
     * @return Liste des animaux importés
     * @throws IOException Si erreur de lecture du fichier
     */
    public List<Betail> importFromCsv(File file) throws IOException {
        List<Betail> animaux = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // Skip header line
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    System.out.println("Processing line " + lineNumber + ": " + line);
                    Betail animal = parseCsvLine(line, lineNumber);
                    if (animal != null) {
                        animaux.add(animal);
                        System.out.println("✅ Parsed animal: " + animal.getType());
                    }
                } catch (Exception e) {
                    System.err.println("⚠️ Erreur ligne " + lineNumber + ": " + e.getMessage());
                }
            }
            System.out.println("ℹ️ Total parsed: " + animaux.size());
        }

        return animaux;
    }

    /**
     * Parse une ligne CSV en objet Betail
     */
    private Betail parseCsvLine(String line, int lineNumber) {
        String[] parts = line.split(",");

        if (parts.length < 6) { // Minimum required columns (without parcelle)
            throw new IllegalArgumentException("Format invalide - au moins 6 colonnes attendues");
        }

        Betail animal = new Betail();
        animal.setType(parts[0].trim());
        animal.setSexe(parts[1].trim());
        animal.setRace(parts[2].trim());

        try {
            animal.setAge(Integer.parseInt(parts[3].trim()));
            animal.setPoids(Double.parseDouble(parts[4].trim()));

            // Handle parcelle_id (optional, default to 1)
            int parcelleId = 1;
            if (parts.length >= 7 && !parts[6].trim().isEmpty()) {
                try {
                    parcelleId = Integer.parseInt(parts[6].trim());
                } catch (NumberFormatException e) {
                    System.out.println("⚠️ Parcelle ID invalide ligne " + lineNumber + ", utilisation par défaut (1)");
                }
            }
            animal.setParcelle_id(parcelleId);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valeur numérique invalide pour âge ou poids");
        }

        animal.setEtat_sante(parts[5].trim());

        return animal;
    }

    /**
     * Génère un fichier CSV template
     */
    public String generateTemplate() {
        return "type,sexe,race,age,poids,etat_sante,parcelle_id\n" +
                "Bovin,Mâle,Holstein,3,450,Bon,1\n" +
                "Ovin,Femelle,Mérinos,2,65,Excellent,2\n" +
                "Caprin,Mâle,Alpine,1,45,Bon,1";
    }
}
