# PrésenTIC — Application de Gestion des Présences (ESATIC)

Projet Final UML et Java (Licence 3 DASI — 2026–2027).

## Prérequis
- **Java 21** (Temurin / OpenJDK 21)
- **Maven 3.9+**
- **Docker** (pour PostgreSQL 16)

## Démarrage rapide (Tout-en-un via Docker)

1. **Lancer PostgreSQL 16 + l'application JavaFX (affichée dans le navigateur via noVNC) :**
   ```bash
   docker compose up --build -d
   ```
   Ouvrez ensuite **http://localhost:6080/vnc.html?autoconnect=true&resize=scale** dans votre navigateur pour utiliser **PrésenTIC**.
   - **Comptes de démonstration (créés automatiquement si la base est vide) :**
     - Administrateur : `admin` / `admin123`
     - Enseignants : `kouassi` / `prof123` et `konan` / `prof123`

2. **Lancer la compilation, Checkstyle et les tests JUnit 5 dans Docker :**
   ```bash
   docker compose --profile test run --rm verify
   ```

## Démarrage local dans Eclipse IDE

1. Démarrer uniquement PostgreSQL : `docker compose up -d postgres`
2. Importer dans Eclipse : *File → Import... → Maven → Existing Maven Projects*.
3. Lancer l'application : clic droit sur `src/main/java/ci/esatic/presentic/Launcher.java` → **Run As → Java Application** (ou `mvn javafx:run`).
4. Placer le logo de l'école (optionnel) dans `src/main/resources/images/logo.png`.

## Paramétrage (`src/main/resources/application.properties`)
- `app.nom` (`APP_NOM`) : `PrésenTIC`
- `app.ecole.sigle` (`APP_ECOLE_SIGLE`) : `ESATIC`
- `app.ecole.nom` (`APP_ECOLE_NOM`) : `ESATIC — École Supérieure Africaine des TIC`
- `app.ecole.logo` (`APP_ECOLE_LOGO`) : `/images/logo.png`

## Documentation & Contribution
- Diagrammes UML : `docs/uml/` (`.drawio`, `.puml` + `.png`) — classeur complet : `docs/uml/presentic-uml.drawio`
- Guide de répartition Lead / Collaborateur et workflow Git : voir `CONTRIBUTING.md`
