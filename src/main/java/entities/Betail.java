package entities;

import java.time.LocalDate;

public class Betail {
    private int id_betail;
    private String type;
    private String sexe;
    private String race;
    private int age;
    private double poids;
    private String etat_sante;
    private LocalDate date_acquisition;
    private int parcelle_id;

    // Constructeurs
    public Betail() {
    }

    public Betail(String type, String sexe, String race, int age, double poids,
                  String etat_sante, LocalDate date_acquisition, int parcelle_id) {
        this.type = type;
        this.sexe = sexe;
        this.race = race;
        this.age = age;
        this.poids = poids;
        this.etat_sante = etat_sante;
        this.date_acquisition = date_acquisition;
        this.parcelle_id = parcelle_id;
    }

    public Betail(int id_betail, String type, String sexe, String race, int age, double poids,
                  String etat_sante, LocalDate date_acquisition, int parcelle_id) {
        this.id_betail = id_betail;
        this.type = type;
        this.sexe = sexe;
        this.race = race;
        this.age = age;
        this.poids = poids;
        this.etat_sante = etat_sante;
        this.date_acquisition = date_acquisition;
        this.parcelle_id = parcelle_id;
    }

    // Getters et Setters
    public int getId_betail() {
        return id_betail;
    }

    public void setId_betail(int id_betail) {
        this.id_betail = id_betail;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getRace() {
        return race;
    }

    public void setRace(String race) {
        this.race = race;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getPoids() {
        return poids;
    }

    public void setPoids(double poids) {
        this.poids = poids;
    }

    public String getEtat_sante() {
        return etat_sante;
    }

    public void setEtat_sante(String etat_sante) {
        this.etat_sante = etat_sante;
    }

    public LocalDate getDate_acquisition() {
        return date_acquisition;
    }

    public void setDate_acquisition(LocalDate date_acquisition) {
        this.date_acquisition = date_acquisition;
    }

    public int getParcelle_id() {
        return parcelle_id;
    }

    public void setParcelle_id(int parcelle_id) {
        this.parcelle_id = parcelle_id;
    }

    // Méthode toString pour l'affichage
    @Override
    public String toString() {
        return "Betail{" +
                "id_betail=" + id_betail +
                ", type='" + type + '\'' +
                ", sexe='" + sexe + '\'' +
                ", race='" + race + '\'' +
                ", age=" + age +
                ", poids=" + poids +
                ", etat_sante='" + etat_sante + '\'' +
                ", date_acquisition=" + date_acquisition +
                ", parcelle_id=" + parcelle_id +
                '}';
    }
}