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

## 3. Répartition des fichiers (zéro conflit Git)

| Zone | Responsable | Fichiers / Packages |
| :--- | :--- | :--- |
| **Socle & CI** | Lead | `pom.xml`, `docker-compose.yml`, `.github/`, `config/`, `enums/`, `entity/`, `dto/`, `transformer/`, `exception/`, `util/`, `view/common/`, `view/auth/`, `UtilisateurRepository`, `AuthService`, `LoginController` |
| **Espace Administrateur** | Lead (`feat/admin`) | `Classe*`, `Matiere*`, `Enseignant*`, `Etudiant*`, `Affectation*`, `view/admin/`, `AffectationServiceTest` |
| **Espace Enseignant & Exports** | Collaborateur (`feat/enseignant-export`) | `FicheAppelRepository`, `LignePresenceRepository`, `AppelService`, `ExportService`, `ExportateurPDF`, `ExportateurExcel`, `AppelController`, `HistoriqueController`, `view/enseignant/`, `AppelServiceTest`, `ExportServiceTest` |

## 4. Workflow Git & Pipeline CI
1. Ne jamais pousser directement sur `main`.
2. Créer sa branche dédiée (`feat/admin` ou `feat/enseignant-export`).
3. Avant chaque push, vérifier en local :
   ```bash
   mvn -B test-compile checkstyle:check test
   ```
4. Ouvrir une **Pull Request** vers `main` : le pipeline GitHub Actions (`.github/workflows/ci.yml`) lance automatiquement la compilation Java 21, Checkstyle et les tests JUnit 5 sur PostgreSQL 16 (`presentic_test`).
