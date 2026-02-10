# 📊 Architecture et Implémentation - Gestion Bétail

## 🎯 Vue Globale de l'Implémentation

Ce document détaille l'architecture complète mise en place pour le système de gestion du bétail.

---

## 1️⃣ Couche Présentation (UI/Controllers)

### Structure MVC avec JavaFX

#### Controllers Créés:

| Classe | Responsabilité | FXML Association |
|--------|-----------------|------------------|
| `MainApp.java` | Point d'entrée JavaFX | - |
| `MainController.java` | Navigation principale | `main.fxml` |
| `BetailListController.java` | Affichage liste animaux (cartes) | `betail_list.fxml` |
| `BetailCardController.java` | Contrôle d'une carte individuelle | `betail_card.fxml` |
| `BetailFormController.java` | Formulaire add/edit animal | `betail_form.fxml` |
| `SuiviSanteListController.java` | Affichage liste suivis | `suivi_list.fxml` |
| `SuiviSanteCardController.java` | Contrôle d'une carte suivi | `suivi_card.fxml` |
| `SuiviSanteFormController.java` | Formulaire add/edit suivi | `suivi_form.fxml` |

### Fichiers FXML Créés:

```
src/main/resources/views/
├── main.fxml                 # Interface principale avec navigation
├── betail_list.fxml          # Liste avec cartes (FlowPane)
├── betail_form.fxml          # Formulaire modal pour animaux
├── betail_card.fxml          # Carte individuelle animal
├── suivi_list.fxml           # Liste des suivis
├── suivi_form.fxml           # Formulaire modal pour suivis
└── suivi_card.fxml           # Carte individuelle suivi
```

### Feuille de Style:
```
src/main/resources/css/
└── styles.css                # Styles modernes (couleurs, animations, boutons)
```

---

## 2️⃣ Couche Métier (Services)

### Services Refactorisés:

#### `BetailService.java`
```java
- Utilise injection de dépendance DAO
- Implémente IService<Betail>
- Méthodes publiques:
  * ajouter(Betail)
  * modifier(Betail)
  * supprimer(int id)
  * afficher() -> List<Betail>
  * rechercherParType(String)
  * rechercherParEtatSante(String)
  * rechercherParParcelle(int)
  * compterAnimaux()
  * obtenirParId(int)
```

#### `SuiviSanteService.java`
```java
- Utilise injection de dépendance DAO
- Implémente IService<SuiviSante>
- Méthodes publiques:
  * ajouter(SuiviSante)
  * modifier(SuiviSante)
  * supprimer(int id)
  * afficher() -> List<SuiviSante>
  * getSuivisParAnimal(int)
  * getSuivisParVeterinaire(String)
  * getSuivisParAnimalNonTries(int)
  * compterSuivis()
  * obtenirParId(int)
```

---

## 3️⃣ Couche d'Accès aux Données (DAO)

### Interfaces DAO Créées:

#### `IDao.java` (Interface générique)
```java
Interface définissant les opérations CRUD standard:
- void create(T entity)
- T read(int id)
- List<T> readAll()
- void update(T entity)
- void delete(int id)
- int count()
```

#### `IBetailDao.java` (Interface spécifique)
```java
Extends IDao<Betail>
Méthodes additionnelles:
- List<Betail> findByType(String type)
- List<Betail> findByEtatSante(String etatSante)
- List<Betail> findByParcelle(int parcelleId)
```

#### `ISuiviSanteDao.java` (Interface spécifique)
```java
Extends IDao<SuiviSante>
Méthodes additionnelles:
- List<SuiviSante> findByBetail(int idBetail)
- List<SuiviSante> findByVeterinaire(String veterinaire)
- List<SuiviSante> findByBetailOrderByDate(int idBetail)
```

### Implémentations DAO Créées:

#### `BetailDao.java`
```java
Implémente IBetailDao
- Gère les opérations CRUD sur la table betail
- Utilise PreparedStatement pour les requêtes SQL
- Inclut le mapping automatique ResultSet -> Betail
- Toutes les méthodes gérent les exceptions SQLException
```

#### `SuiviSanteDao.java`
```java
Implémente ISuiviSanteDao
- Gère les opérations CRUD sur la table suivi_sante
- Utilise PreparedStatement pour les requêtes SQL
- Inclut le mapping automatique ResultSet -> SuiviSante
- Toutes les méthodes gérent les exceptions SQLException
```

---

## 4️⃣ Entités (Inchangées)

### `Betail.java`
```java
Propriétés:
- id_betail: int
- type: String (Bovin, Ovin, Caprin, Équin, Porcin)
- sexe: String (Mâle, Femelle)
- race: String
- age: int
- poids: double
- etat_sante: String
- date_acquisition: LocalDate
- parcelle_id: int
```

### `SuiviSante.java`
```java
Propriétés:
- id_suivi: int
- date_suivi: LocalDate
- diagnostic: String
- traitement: String
- veterinaire: String
- observations: String
- id_betail: int (FK vers Betail)
```

---

## 5️⃣ Utilitaires

### `MyDataBase.java` (Singleton)
```java
- Pattern Singleton pour gérer une unique connexion
- Initialise automatiquement le driver MySQL
- Fournit la connexion via getInstance().getConnection()
- Configuration centralisée (HOST, USER, PASSWORD)
```

---

## 📐 Diagramme de Flux de Données

```
┌─────────────────────────────────────────────┐
│         Utilisateur (Navigateur)            │
│  (Clique sur boutons, remplit formulaires)  │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│         Controllers (JavaFX)                │
│  -Gère les événements utilisateur          │
│  -Affiche/met à jour l'UI                  │
│  -Crée/obtient les Services                │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│         Services (Métier)                   │
│  -Logique métier                            │
│  -Validation                                │
│  -Utilise les DAOs                          │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│         DAOs (Accès données)                │
│  -Requêtes SQL                              │
│  -Mapping des résultats                     │
│  -Gestion des transactions                  │
└────────────────┬────────────────────────────┘
                 │
┌────────────────▼────────────────────────────┐
│         Base de Données MySQL               │
│  -Tables: betail, suivi_sante               │
│  -Persistance des données                   │
└─────────────────────────────────────────────┘
```

---

## 🔄 Flux d'Interaction Détaillé

### Exemple 1: Ajouter un Animal

```sequence
Utilisateur -> BetailListController: Click "Ajouter Animal"
BetailListController -> BetailFormController: Créer formulaire
Utilisateur -> BetailFormController: Remplir et valider
BetailFormController -> BetailService: ajouter(animal)
BetailService -> BetailDao: create(animal)
BetailDao -> MyDataBase: Exécuter INSERT
MyDataBase -> MySQL: INSERT INTO betail
MySQL -> BetailDao: Confirmation
BetailDao -> BetailService: ✅ Succès
BetailService -> BetailFormController: ✅ Animal ajouté
BetailFormController -> BetailListController: Callback: refreshList()
BetailListController -> BetailService: afficher()
BetailService -> BetailDao: readAll()
BetailDao -> MySQL: SELECT * FROM betail
MySQL -> BetailDao: Résultats
BetailDao -> BetailService: List<Betail>
BetailService -> BetailListController: List<Betail>
BetailListController -> Utilisateur: Afficher cartes mises à jour
```

### Exemple 2: Rechercher/Filtrer

```sequence
Utilisateur -> BetailListController: Saisir texte recherche
BetailListController: applyFilters()
BetailListController: Stream filter sur allAnimaux
BetailListController -> Utilisateur: Afficher cartes filtrées
```

### Exemple 3: Supprimer un Animal

```sequence
Utilisateur -> BetailCardController: Click "Supprimer"
BetailCardController -> BetailService: supprimer(id)
BetailService -> BetailDao: delete(id)
BetailDao -> MySQL: DELETE FROM betail
MySQL -> BetailDao: ✅ Supprimé
BetailDao -> BetailService: ✅
BetailService -> BetailCardController: ✅
BetailCardController -> BetailListController: refreshList()
BetailListController -> Utilisateur: Affichage mis à jour
```

---

## 💾 Schéma Base de Données

```sql
-- Table Betail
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

-- Table Suivi Santé
CREATE TABLE suivi_sante (
    id_suivi INT PRIMARY KEY AUTO_INCREMENT,
    date_suivi DATE NOT NULL,
    diagnostic TEXT NOT NULL,
    traitement TEXT,
    veterinaire VARCHAR(100),
    observations TEXT,
    id_betail INT NOT NULL,
    FOREIGN KEY (id_betail) REFERENCES betail(id_betail)
);

-- Indices optionnels pour performance
CREATE INDEX idx_type ON betail(type);
CREATE INDEX idx_etat_sante ON betail(etat_sante);
CREATE INDEX idx_id_betail_suivi ON suivi_sante(id_betail);
CREATE INDEX idx_veterinaire ON suivi_sante(veterinaire);
```

---

## 🎨 Interface Utilisateur - Fonctionnalités

### Vue Principale
- Navigation en haut avec onglets (Animaux, Suivi Santé, Paramètres)
- Fond moderne avec couleurs professionnelles (#2c3e50, #3498db, #ecf0f1)

### Vue Animaux (Cartes)
- **FlowPane** avec cartes responsives
- Chaque carte affiche:
  - Type et ID
  - Genre (badge coloré)
  - Race
  - Âge
  - Poids
  - État de santé (couleur dynamique selon l'état)
  - Parcelle
  - Boutons: Éditer, Supprimer, Voir Santé

### Vue Suivis (Listes)
- VBox avec suivis triés
- Chaque carte affiche:
  - Animal #ID
  - Date du suivi
  - Diagnostic
  - Traitement
  - Vétérinaire
  - Observations
  - Boutons: Éditer, Supprimer

### Formulaires Modaux
- Grilles GridPane avec champs structurés
- Validation intégrée
- Spinners pour les nombres (âge, poids, parcelle)
- DatePicker pour les dates
- ComboBoxes pour les énumérations

---

## 🚀 Performance et Optimisation

### Threading
```java
// Opérations longues en arrière-plan
new Thread(() -> {
    allAnimaux = betailService.afficher();
    Platform.runLater(this::displayAnimaux);
}).start();
```

### Filtrage Local
```java
// Filtrage côté client (rapide) après chargement
List<Betail> filtered = allAnimaux.stream()
    .filter(...)
    .toList();
```

### Queries Optimisées
```java
// Requêtes avec PreparedStatement (plus sûr et rapide)
PreparedStatement pst = connection.prepareStatement(query);
pst.setString(1, value);
```

---

## 📦 Dépendances Maven

```xml
<!-- MySQL Connector -->
<artifactId>mysql-connector-java</artifactId>
<version>8.0.33</version>

<!-- JavaFX Controls -->
<artifactId>javafx-controls</artifactId>
<version>21.0.2</version>

<!-- JavaFX FXML -->
<artifactId>javafx-fxml</artifactId>
<version>21.0.2</version>
```

---

## 🧪 Testabilité

### Injection de Dépendance
```java
// Constructeur par défaut
public BetailService() {
    this.betailDao = new BetailDao();
}

// Constructeur injectable (pour les tests)
public BetailService(IBetailDao betailDao) {
    this.betailDao = betailDao;
}
```

Permet de tester avec des mocks :
```java
IBetailDao mockDao = mock(IBetailDao.class);
BetailService service = new BetailService(mockDao);
```

---

## 📋 Points Clés de l'Implémentation

### ✅ Points Forts

1. **Séparation des Responsabilités** : Chaque couche a une responsabilité claire
2. **Réutilisabilité** : Interfaces génériques et services réutilisables
3. **Testabilité** : Injection de dépendance permet les tests unitaires
4. **Scalabilité** : Facile d'ajouter de nouvelles entités (Parcelle, Vétérinaire, etc.)
5. **Maintenabilité** : Code organisé et documenté
6. **UI/UX Moderne** : Cartes, styles CSS, interaction fluide
7. **Gestion d'Erreurs** : Try-catch exception handling partout
8. **Asynchronisme** : Threading pour ne pas bloquer l'UI

### 🔄 Patterns Utilisés

- **DAO Pattern** : Abstraction de l'accès aux données
- **Service Layer Pattern** : Logique métier centralisée
- **MVC Pattern** : Controllers séparent la logique de l'UI
- **Singleton Pattern** : MyDataBase pour une unique connection
- **Observer Pattern** : Listeners JavaFX pour les changements UI
- **Factory Pattern** : Création des DAOs et Services
- **Template Method** : Méthodes génériques dans IDao

---

## 📈 Améliorations Futures

1. **Persistance Avancée**
   - Hibernate/JPA pour ORM
   - Migrations DB avec Flyway

2. **Sécurité**
   - Authentification utilisateurs
   - Cryptage mots de passe
   - Audit trail

3. **Fonctionnalités Additionnelles**
   - Rapports PDF/Excel
   - Graphiques statistiques
   - Push notifications
   - API REST

4. **Infrastructure**
   - Docker support
   - CI/CD pipeline
   - Caching (Redis)
   - Logging (Log4j)

---

**Document généré le** : Février 2026
**Version** : 1.0.0
**Auteur** : Architecture Team
