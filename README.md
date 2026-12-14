# PrésenTIC — Application de Gestion des Présences (ESATIC)

Projet Final UML et Java (Licence 3 DASI — 2026–2027).

## Prérequis
- **Java 21** (Temurin / OpenJDK 21)
- **Maven 3.9+**
- **Docker** (pour PostgreSQL 16)

## Démarrage rapide

1. **Démarrer PostgreSQL 16 via Docker Compose :**
   ```bash
   docker compose up -d
   ```

2. **Placer le logo de l'école (optionnel) :**
   Déposer l'image dans `src/main/resources/images/logo.png` (le nom de l'application, le nom de l'école et le chemin du logo sont paramétrables dans `src/main/resources/application.properties`).

3. **Compiler et vérifier la qualité du code :**
   ```bash
   mvn -B test-compile checkstyle:check
   ```

4. **Exécuter les tests :**
   ```bash
   mvn -B test
   ```

5. **Lancer PrésenTIC :**
   ```bash
   mvn javafx:run
   ```
   *(Ou exécuter directement `ci.esatic.presentic.Launcher` depuis IntelliJ / VS Code.)*

## Paramétrage (`src/main/resources/application.properties`)
- `app.nom` (`APP_NOM`) : `PrésenTIC`
- `app.ecole.sigle` (`APP_ECOLE_SIGLE`) : `ESATIC`
- `app.ecole.nom` (`APP_ECOLE_NOM`) : `ESATIC — École Supérieure Africaine des TIC`
- `app.ecole.logo` (`APP_ECOLE_LOGO`) : `/images/logo.png`

## Documentation & Contribution
- Diagrammes UML : `docs/uml/` (`.puml` + `.png`)
- Guide de répartition Lead / Collaborateur et workflow Git : voir `CONTRIBUTING.md`
