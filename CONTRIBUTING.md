# Guide de Contribution — PrésenTIC (Répartition Lead / Collaborateur)

## 1. Architecture en couches (`ci.esatic.presentic`)
```text
view (JavaFX pur + AtlantaFX)
  ↓
controller (100 % Java pur — aucun @FXML, aucun import JavaFX)
  ↓
service (règles métier, validations, orchestration)
  ↓
repository (JDBC PostgreSQL uniquement)
  ↓
PostgreSQL 16 (soft delete is_deleted sur toutes les tables)
```
- **Symétrie stricte :** chaque entité métier dispose de sa chaîne `entity` → `dto` → `transformer` → `repository` → `service` → `controller`.
- **Aucune entité** ne doit remonter dans `controller/` ou `view/` : utilisez toujours les `dto/` via les `transformer/`.

## 2. Règle obligatoire du Soft Delete (`is_deleted`)
- **Aucune suppression physique (`DELETE FROM`)** n'est autorisée.
- Toute suppression exécute : `UPDATE <table> SET is_deleted = TRUE WHERE id = ?`.
- Toute requête de lecture active filtre : `WHERE is_deleted = FALSE`.
- Les contraintes d'unicité sont gérées en base par des **index uniques partiels** (`WHERE is_deleted = FALSE`).

## 3. Répartition des dossiers (architecture modulaire, zéro conflit Git)

Chaque entité métier dispose de son propre dossier contenant ses sous-dossiers `entity/`, `dto/`, `transformer/`, `repository/`, `service/` et `controller/`.

| Zone | Responsable | Dossiers / Packages |
| :--- | :--- | :--- |
| **Socle & CI** | Lead | `pom.xml`, `Dockerfile`, `docker-compose.yml`, `.github/`, `config/`, `enums/`, `exception/`, `util/`, `view/common/`, `view/auth/`, `auth/` |
| **Espace Administrateur** | Lead (`feat/admin`) | `classe/`, `matiere/`, `enseignant/`, `etudiant/`, `affectation/`, `view/admin/`, `AuthServiceTest`, `AffectationServiceTest` |
| **Espace Enseignant & Exports** | Collaborateur (`feat/enseignant-export`) | `appel/` (`entity/`, `dto/`, `transformer/`, `repository/`, `service/`, `controller/`), `export/` (`ExportateurPDF`, `ExportateurExcel`, `ExportService`), `view/enseignant/`, `AppelServiceTest`, `ExportServiceTest` |

## 4. Configuration obligatoire d'Eclipse IDE

1. Importer le projet via **File → Import... → Maven → Existing Maven Projects**.
2. Configurer les **4 réglages obligatoires** (pour éviter les blocages Checkstyle sur GitHub Actions) :
   - **UTF-8** : *General → Workspace → Text file encoding* → `UTF-8`.
   - **Zéro tabulation** : *Java → Code Style → Formatter* → nouveau profil avec *Tab policy* = **`Spaces only`** (taille `4`).
   - **Éditeur texte** : *General → Editors → Text Editors* → cocher **`Insert spaces for tabs`**.
   - **Zéro `import *`** : *Java → Code Style → Organize Imports* → mettre *Number of imports needed for `.*`* à **`99`** (et static = **`99`**).
3. Lancer l'application dans Eclipse : clic droit sur `Launcher.java` (jamais `MainApp.java`) → **Run As → Java Application**.
4. Voir ses fichiers à coder : **Window → Show View → Tasks** (`TODO [LEAD]` ou `TODO [COLLABORATEUR]`).

## 5. Workflow Git, Docker & Pipeline CI
1. Ne jamais pousser directement sur `main`.
2. Créer sa branche dédiée (`feat/admin` ou `feat/enseignant-export`).
3. Avant chaque push, vérifier en local (via Docker ou Maven) :
   ```bash
   docker compose up -d postgres
   docker compose --profile test run --rm verify
   ```
   *(Ou en local : `DB_URL=jdbc:postgresql://localhost:5432/presentic_test DB_USER=presentic_user DB_PASSWORD=presentic_pass mvn -B test-compile checkstyle:check test`.)*
4. Ouvrir une **Pull Request** vers `main` : le pipeline GitHub Actions (`.github/workflows/ci.yml`) lance automatiquement la compilation Java 21, Checkstyle et les tests JUnit 5 sur PostgreSQL 16 (`presentic_test`).
