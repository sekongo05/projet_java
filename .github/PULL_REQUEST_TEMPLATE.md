## Description des changements
<!-- Résume brièvement ce qui a été implémenté ou corrigé -->

## Périmètre concerné
- [ ] Socle / Configuration
- [ ] Module Administrateur (Lead)
- [ ] Module Enseignant & Exports (Collaborateur)
- [ ] Diagrammes UML / Documentation

## Checklist avant revue par le Lead
- [ ] `mvn -B test-compile checkstyle:check` passe sans erreur
- [ ] `mvn -B test` passe sur PostgreSQL
- [ ] Toutes les requêtes `SELECT` filtrent `is_deleted = FALSE`
- [ ] Toutes les suppressions utilisent le soft delete (`UPDATE ... SET is_deleted = TRUE`)
- [ ] Aucun SQL hors du package `repository/`
- [ ] Aucun import JavaFX ni `@FXML` dans `controller/`, `service/`, `repository/`, `entity/`, `dto/`, `transformer/`
