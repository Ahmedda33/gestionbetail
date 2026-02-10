# 🐑 Gestion Bétail - Système de Gestion des Animaux

Une application moderne de gestion du bétail avec interface JavaFX et architecture DAO, construite avec Maven.

## 📋 Table des matières

- [Architecture](#architecture)
- [Structure du Projet](#structure-du-projet)
- [Installation](#installation)
- [Utilisation](#utilisation)
- [Fonctionnalités](#fonctionnalités)
- [Configuration](#configuration)

## 🏗️ Architecture

L'application suit le **pattern DAO** (Data Access Object) avec une séparation claire des responsabilités :

```
┌─────────────────────────────────────────┐
│        Couche Présentation (UI)         │
│   Controllers + FXML Views (Modern)     │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│      Couche Métier (Services)           │
│   BetailService, SuiviSanteService      │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│      Couche Accès aux Données (DAO)     │
│   BetailDao, SuiviSanteDao              │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│       Base de Données MySQL             │
│    Tables: betail, suivi_sante          │
└─────────────────────────────────────────┘
```

## 📁 Structure du Projet

```
Gestionbetail/
├── src/
│   └── main/
│       ├── java/
│       │   ├── controllers/
│       │   │   ├── MainApp.java                 # Application principale JavaFX
│       │   │   ├── MainController.java          # Navigation principale
│       │   │   ├── BetailListController.java    # Affichage liste animaux (cartes)
│       │   │   ├── BetailCardController.java    # Contrôle d'une carte animal
│       │   │   ├── BetailFormController.java    # Formulaire add/edit animal
│       │   │   ├── SuiviSanteListController.java
│       │   │   ├── SuiviSanteCardController.java
│       │   │   └── SuiviSanteFormController.java
│       │   ├── dao/
│       │   │   ├── IDao.java                    # Interface générique DAO
│       │   │   ├── IBetailDao.java              # Interface spécifique Betail
│       │   │   ├── ISuiviSanteDao.java          # Interface spécifique SuiviSante
│       │   │   ├── BetailDao.java               # Implémentation DAO Betail
│       │   │   └── SuiviSanteDao.java           # Implémentation DAO SuiviSante
│       │   ├── entities/
│       │   │   ├── Betail.java                  # Entité animal
│       │   │   └── SuiviSante.java              # Entité suivi santé
│       │   ├── services/
│       │   │   ├── IService.java                # Interface service générique
│       │   │   ├── BetailService.java           # Service métier animal
│       │   │   └── SuiviSanteService.java       # Service métier suivi
│       │   ├── tests/
│       │   │   └── Main.java                    # Tests console
│       │   └── utils/
│       │       └── MyDataBase.java              # Singleton DB connection
│       └── resources/
│           ├── views/
│           │   ├── main.fxml                    # Vue principale
│           │   ├── betail_list.fxml             # Liste animaux
│           │   ├── betail_form.fxml             # Formulaire animal
│           │   ├── betail_card.fxml             # Carte animal
│           │   ├── suivi_list.fxml              # Liste suivis
│           │   ├── suivi_form.fxml              # Formulaire suivi
│           │   └── suivi_card.fxml              # Carte suivi
│           └── css/
│               └── styles.css                   # Styles modernes
├── pom.xml                                      # Configuration Maven
└── README.md                                    # Ce fichier
```

## 🚀 Installation

### Prérequis

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- JavaFX 21.0.2

### Étapes

1. **Cloner ou ouvrir le projet**
   ```bash
   cd Gestionbetail
   ```

2. **Configurer la base de données**

   Modifier `src/main/java/utils/MyDataBase.java` :
   ```java
   private final String URL = "jdbc:mysql://localhost:3306/gestionbetail";
   private final String USER = "root";
   private final String PASSWORD = "votre_mot_de_passe";
   ```

3. **Créer les tables MySQL**
   ```sql
   CREATE DATABASE IF NOT EXISTS gestionbetail;
   USE gestionbetail;

   CREATE TABLE betail (
       id_betail INT PRIMARY KEY AUTO_INCREMENT,
       type VARCHAR(50) NOT NULL,
       sexe VARCHAR(20) NOT NULL,
       race VARCHAR(50) NOT NULL,
       age INT NOT NULL,
       poids DOUBLE NOT NULL,
       etat_sante VARCHAR(50) NOT NULL,
       date_acquisition DATE NOT NULL,
       parcelle_id INT NOT NULL
   );

   CREATE TABLE suivi_sante (
       id_suivi INT PRIMARY KEY AUTO_INCREMENT,
       date_suivi DATE NOT NULL,
       diagnostic TEXT NOT NULL,
       traitement TEXT,
       veterinaire VARCHAR(100),
       observations TEXT,
       id_betail INT NOT NULL,
       FOREIGN KEY (id_betail) REFERENCES betail(id_betail) ON DELETE CASCADE
   );
   ```

4. **Compiler et lancer**
   ```bash
   mvn clean compile
   mvn javafx:run
   ```

## 💡 Utilisation

### Interface Principale

L'application s'ouvre avec une interface moderne comportant :

- **Menu de navigation** (Animaux, Suivi Santé, Paramètres)
- **Zone de contenu** affichant les données en **cartes modernes**
- **Barre de recherche et filtres**

### Gestion des Animaux

#### ➕ Ajouter un Animal

1. Cliquez sur le bouton "➕ Ajouter Animal"
2. Remplissez le formulaire avec les détails de l'animal
3. Cliquez sur "Enregistrer"

**Champs disponibles :**
- Type (Bovin, Ovin, Caprin, Équin, Porcin)
- Sexe (Mâle, Femelle)
- Race
- Âge (en années)
- Poids (en kg)
- État de santé (Excellent, Bon, Moyen, Mauvais)
- Date d'acquisition
- Parcelle ID

#### 🔍 Rechercher et Filtrer

- **Recherche** : Saisissez un type, race ou ID
- **Filtrage par type** : Sélectionnez le type d'animal dans la liste déroulante
- Les résultats s'affichent instantanément en cartes

#### ✏️ Éditer un Animal

1. Cliquez sur "✏️ Éditer" sur la carte de l'animal
2. Modifiez les informations
3. Cliquez sur "Enregistrer"

#### 🗑️ Supprimer un Animal

1. Cliquez sur "🗑️ Supprimer" sur la carte
2. Confirmez la suppression

#### 🏥 Consulter la Santé

Cliquez sur "🏥 Santé" pour consulter l'historique de suivi de l'animal

### Suivi de Santé

#### ➕ Ajouter un Suivi

1. Allez dans l'onglet "🏥 Suivi Santé"
2. Cliquez sur "➕ Ajouter Suivi"
3. Sélectionnez l'animal concerné
4. Remplissez les détails du suivi
5. Cliquez sur "Enregistrer"

#### Détails du Suivi

- **Date** : Date de la visite
- **Diagnostic** : Diagnostic du vétérinaire
- **Traitement** : Traitement appliqué
- **Vétérinaire** : Nom du vétérinaire
- **Observations** : Notes supplémentaires

## ✨ Fonctionnalités

### Implémentées ✅

- ✅ **CRUD Complet** : Create, Read, Update, Delete
- ✅ **Interface Moderne** : Cartes avec design moderne
- ✅ **Recherche et Filtrage** : Recherche instantanée
- ✅ **Formulaires Réactifs** : Ajout/modification d'animaux et suivis
- ✅ **Validation des Données** : Vérification avant sauvegarde
- ✅ **Architecture DAO** : Séparation clean des responsabilités
- ✅ **Services Métier** : Logique métier isolée
- ✅ **Injection de Dépendances** : Services testables
- ✅ **Gestion des Erreurs** : Messages d'erreur clairs
- ✅ **Threading** : Opérations asynchrones pour la réactivité

### À Venir 🔄

- 📊 Rapports et statistiques
- 📈 Graphiques de suivi
- 🔔 Notifications et alertes
- 📱 Export données (PDF, Excel)
- 🔐 Système de rôles et permissions
- 📷 Galerie photos des animaux

## 🔧 Configuration

### Base de Données

Modifiez `MyDataBase.java` pour adapter la connexion :

```java
private final String URL = "jdbc:mysql://localhost:3306/gestionbetail";
private final String USER = "root";
private final String PASSWORD = "votre_mdp";
```

### Style et Thème

Les styles sont définis dans `src/main/resources/css/styles.css`. Vous pouvez les personnaliser :

```css
/* Exemple de personnalisation */
.btn-primary {
    -fx-background-color: #votreCouleur;
}
```

## 📚 Patterns et Best Practices

### DAO Pattern
```java
// Utilisation de l'interface générique IDao
public interface IDao<T> {
    void create(T entity) throws SQLException;
    T read(int id) throws SQLException;
    List<T> readAll() throws SQLException;
    void update(T entity) throws SQLException;
    void delete(int id) throws SQLException;
}
```

### Service Layer
```java
// Service utilisant l'injection de dépendance
public class BetailService implements IService<Betail> {
    private final IBetailDao betailDao;
    
    public BetailService() {
        this.betailDao = new BetailDao();
    }
    // ...
}
```

### Controllers
```java
// Controller chargant les données de manière asynchrone
private void loadAnimaux() {
    new Thread(() -> {
        allAnimaux = betailService.afficher();
        Platform.runLater(this::displayAnimaux);
    }).start();
}
```

## 🐛 Dépannage

### Erreur de Connexion BD
**Problème** : "Erreur de connexion MySQL"
**Solution** : Vérifiez :
- MySQL est lancé
- Identifiants corrects dans MyDataBase.java
- Base de données existe

### Erreur FXML
**Problème** : "Erreur lors du chargement du fichier FXML"
**Solution** : 
- Vérifiez que les fichiers FXML sont dans `resources/views/`
- Vérifiez les chemins dans les FXMLLoader

### Affichage incomplet
**Problème** : Les cartes ne s'affichent pas complètement
**Solution** :
- Agrandissez la fenêtre
- Vérifiez les CSS dans `styles.css`

## 📄 Licence

Ce projet est libre d'utilisation pour la gestion du bétail.

## 👤 Auteur

Développé pour le système de gestion du bétail.

---

**Dernière mise à jour** : Février 2026
**Version** : 1.0.0
