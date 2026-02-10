package entities;

import java.time.LocalDate;

public class SuiviSante {
    private int id_suivi;
    private LocalDate date_suivi;
    private String diagnostic;
    private String traitement;
    private String veterinaire;
    private String observations;
    private int id_betail;

    // Constructeurs
    public SuiviSante() {
    }

    public SuiviSante(LocalDate date_suivi, String diagnostic, String traitement,
                      String veterinaire, String observations, int id_betail) {
        this.date_suivi = date_suivi;
        this.diagnostic = diagnostic;
        this.traitement = traitement;
        this.veterinaire = veterinaire;
        this.observations = observations;
        this.id_betail = id_betail;
    }

    public SuiviSante(int id_suivi, LocalDate date_suivi, String diagnostic, String traitement,
                      String veterinaire, String observations, int id_betail) {
        this.id_suivi = id_suivi;
        this.date_suivi = date_suivi;
        this.diagnostic = diagnostic;
        this.traitement = traitement;
        this.veterinaire = veterinaire;
        this.observations = observations;
        this.id_betail = id_betail;
    }

    // Getters et Setters
    public int getId_suivi() {
        return id_suivi;
    }

    public void setId_suivi(int id_suivi) {
        this.id_suivi = id_suivi;
    }

    public LocalDate getDate_suivi() {
        return date_suivi;
    }

    public void setDate_suivi(LocalDate date_suivi) {
        this.date_suivi = date_suivi;
    }

    public String getDiagnostic() {
        return diagnostic;
    }

    public void setDiagnostic(String diagnostic) {
        this.diagnostic = diagnostic;
    }

    public String getTraitement() {
        return traitement;
    }

    public void setTraitement(String traitement) {
        this.traitement = traitement;
    }

    public String getVeterinaire() {
        return veterinaire;
    }

    public void setVeterinaire(String veterinaire) {
        this.veterinaire = veterinaire;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public int getId_betail() {
        return id_betail;
    }

    public void setId_betail(int id_betail) {
        this.id_betail = id_betail;
    }

    // Méthode toString
    @Override
    public String toString() {
        return "SuiviSante{" +
                "id_suivi=" + id_suivi +
                ", date_suivi=" + date_suivi +
                ", diagnostic='" + diagnostic + '\'' +
                ", traitement='" + traitement + '\'' +
                ", veterinaire='" + veterinaire + '\'' +
                ", observations='" + observations + '\'' +
                ", id_betail=" + id_betail +
                '}';
    }
}