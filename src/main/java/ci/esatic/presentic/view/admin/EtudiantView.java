package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.etudiant.controller.EtudiantController;
import ci.esatic.presentic.etudiant.dto.EtudiantDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Écran JavaFX de gestion des étudiants et de leur affectation à une classe (Java pur + AtlantaFX).
 */
public class EtudiantView extends BorderPane {
    private final EtudiantController controller;
    private final ObservableList<EtudiantDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<EtudiantDto> filteredData = new FilteredList<>(masterData, e -> true);

    private final TableView<EtudiantDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<ClasseDto> filtreClasseCombo = new ComboBox<>();
    private final Label countPill = new Label("0 étudiant");
    private final Label modeBadge = new Label("Création");
    private final TextField matriculeField = new TextField();
    private final TextField nomField = new TextField();
    private final TextField prenomField = new TextField();
    private final ComboBox<ClasseDto> classeCombo = new ComboBox<>();
    private final Button btnEnregistrer = new Button("Enregistrer");
    private final Button btnSupprimer = new Button("Supprimer");
    private EtudiantDto selection;

    public EtudiantView(EtudiantController controller) {
        this.controller = controller;
        setPadding(new Insets(22));

        setTop(creerEntete());

        configurerTable();
        VBox tableCard = new VBox(table);
        tableCard.getStyleClass().add("crud-table-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(tableCard);
        BorderPane.setMargin(tableCard, new Insets(14, 16, 0, 0));

        VBox form = creerFormulaire();
        setRight(form);
        BorderPane.setMargin(form, new Insets(14, 0, 0, 0));

        rafraichir();
        mettreAJourEtatMode();
    }

    private VBox creerEntete() {
        Label titre = new Label("Gestion des étudiants");
        titre.getStyleClass().add("crud-title");

        Label sousTitre = new Label("Inscrivez les étudiants et rattachez-les à leur promotion.");
        sousTitre.getStyleClass().add("crud-subtitle");

        VBox titleGroup = new VBox(2, titre, sousTitre);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countPill.getStyleClass().add("count-pill");
        HBox headerRow = new HBox(12, titleGroup, spacer, countPill);
        headerRow.getStyleClass().add("crud-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Rechercher par matricule, nom ou prénom...");
        searchField.getStyleClass().add("crud-input");
        searchField.setPrefHeight(38);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre());

        filtreClasseCombo.setPromptText("Toutes les classes");
        filtreClasseCombo.setPrefWidth(230);
        filtreClasseCombo.setPrefHeight(38);
        filtreClasseCombo.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre());

        Button btnReinitialiserFiltre = new Button("Tout afficher");
        btnReinitialiserFiltre.getStyleClass().add("crud-secondary-btn");
        btnReinitialiserFiltre.setOnAction(e -> {
            searchField.clear();
            filtreClasseCombo.setValue(null);
        });

        HBox filterBar = new HBox(10, searchField, filtreClasseCombo, btnReinitialiserFiltre);
        filterBar.getStyleClass().add("crud-toolbar");
        filterBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        return new VBox(12, headerRow, filterBar);
    }

    private void configurerTable() {
        table.getStyleClass().addAll(Styles.STRIPED, "crud-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(38);

        Label emptyLabel = new Label("Aucun étudiant trouvé.");
        emptyLabel.getStyleClass().add("crud-empty-label");
        table.setPlaceholder(emptyLabel);

        TableColumn<EtudiantDto, String> colMat = new TableColumn<>("Matricule");
        colMat.setMinWidth(130);
        colMat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMatricule()));

        TableColumn<EtudiantDto, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));

        TableColumn<EtudiantDto, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrenom()));

        TableColumn<EtudiantDto, String> colClasse = new TableColumn<>("Classe");
        colClasse.setCellValueFactory(data -> {
            EtudiantDto dto = data.getValue();
            String texte = dto.getClasseCode() != null ? dto.getClasseCode() : "";
            return new SimpleStringProperty(texte);
        });

        table.getColumns().addAll(colMat, colNom, colPrenom, colClasse);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selection = newSel;
            if (newSel != null) {
                matriculeField.setText(newSel.getMatricule());
                nomField.setText(newSel.getNom());
                prenomField.setText(newSel.getPrenom());
                classeCombo.getItems().stream()
                        .filter(c -> c.getId().equals(newSel.getIdClasse()))
                        .findFirst()
                        .ifPresent(classeCombo::setValue);
            }
            mettreAJourEtatMode();
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(12);
        form.setPrefWidth(340);
        form.getStyleClass().add("crud-form-card");

        Label lblForm = new Label("Détails de l'étudiant");
        lblForm.getStyleClass().add("crud-form-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox formHeader = new HBox(8, lblForm, spacer, modeBadge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        matriculeField.setPromptText("Ex. ETU-2026-001");
        matriculeField.getStyleClass().add("crud-input");
        matriculeField.setPrefHeight(38);

        nomField.setPromptText("Ex. DIALLO");
        nomField.getStyleClass().add("crud-input");
        nomField.setPrefHeight(38);

        prenomField.setPromptText("Ex. Aminata");
        prenomField.getStyleClass().add("crud-input");
        prenomField.setPrefHeight(38);

        classeCombo.setPromptText("Choisir une classe");
        classeCombo.setMaxWidth(Double.MAX_VALUE);
        classeCombo.setPrefHeight(38);

        VBox nomBox = creerChamp("Nom *", nomField);
        VBox prenomBox = creerChamp("Prénom *", prenomField);
        HBox.setHgrow(nomBox, Priority.ALWAYS);
        HBox.setHgrow(prenomBox, Priority.ALWAYS);
        HBox identiteRow = new HBox(10, nomBox, prenomBox);

        btnEnregistrer.getStyleClass().add("crud-primary-btn");
        btnEnregistrer.setMaxWidth(Double.MAX_VALUE);
        btnEnregistrer.setOnAction(e -> enregistrer());

        Button btnNouveau = new Button("Nouveau");
        btnNouveau.getStyleClass().add("crud-secondary-btn");
        btnNouveau.setMaxWidth(Double.MAX_VALUE);
        btnNouveau.setOnAction(e -> reinitialiserFormulaire());

        btnSupprimer.getStyleClass().add("crud-danger-btn");
        btnSupprimer.setMaxWidth(Double.MAX_VALUE);
        btnSupprimer.setOnAction(e -> supprimer());

        HBox actionsSecondaires = new HBox(8, btnNouveau, btnSupprimer);
        HBox.setHgrow(btnNouveau, Priority.ALWAYS);
        HBox.setHgrow(btnSupprimer, Priority.ALWAYS);

        form.getChildren().addAll(
                formHeader,
                creerChamp("Matricule *", matriculeField),
                identiteRow,
                creerChamp("Classe *", classeCombo),
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
    }

    private VBox creerChamp(String libelle, Control champ) {
        Label lbl = new Label(libelle);
        lbl.getStyleClass().add("crud-field-label");
        return new VBox(5, lbl, champ);
    }

    private void mettreAJourEtatMode() {
        modeBadge.getStyleClass().removeAll("mode-badge-create", "mode-badge-edit");
        if (selection == null) {
            modeBadge.setText("Création");
            modeBadge.getStyleClass().add("mode-badge-create");
            btnEnregistrer.setText("Inscrire l'étudiant");
            btnSupprimer.setDisable(true);
        } else {
            modeBadge.setText("Modification");
            modeBadge.getStyleClass().add("mode-badge-edit");
            btnEnregistrer.setText("Mettre à jour");
            btnSupprimer.setDisable(false);
        }
    }

    private void enregistrer() {
        try {
            ClasseDto classeChoisie = classeCombo.getValue();
            Integer idClasse = classeChoisie != null ? classeChoisie.getId() : null;
            if (selection == null) {
                controller.creerEtudiant(
                        matriculeField.getText(),
                        nomField.getText(),
                        prenomField.getText(),
                        idClasse
                );
                Alerts.info("Étudiant créé", "L'étudiant a été enregistré avec succès.");
            } else {
                controller.modifierEtudiant(
                        selection.getId(),
                        matriculeField.getText(),
                        nomField.getText(),
                        prenomField.getText(),
                        idClasse
                );
                Alerts.info("Étudiant modifié", "Les informations de l'étudiant ont été mises à jour.");
            }
            reinitialiserFormulaire();
            rafraichir();
        } catch (MetierException ex) {
            Alerts.erreur("Validation", ex.getMessage());
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur technique", ex.getMessage());
        }
    }

    private void supprimer() {
        if (selection == null) {
            Alerts.erreur("Sélection requise", "Veuillez sélectionner un étudiant à supprimer.");
            return;
        }
        if (Alerts.confirmer("Confirmation", "Supprimer l'étudiant « " + selection.getNomComplet() + " » ?")) {
            try {
                controller.supprimerEtudiant(selection.getId());
                reinitialiserFormulaire();
                rafraichir();
            } catch (RuntimeException ex) {
                Alerts.erreur("Suppression impossible", ex.getMessage());
            }
        }
    }

    private void reinitialiserFormulaire() {
        selection = null;
        table.getSelectionModel().clearSelection();
        matriculeField.clear();
        nomField.clear();
        prenomField.clear();
        classeCombo.setValue(null);
        mettreAJourEtatMode();
    }

    private void rafraichir() {
        List<ClasseDto> classes = controller.listerClasses();
        classeCombo.getItems().setAll(classes);
        filtreClasseCombo.getItems().setAll(classes);
        masterData.setAll(controller.listerEtudiants());
        appliquerFiltre();
    }

    private void appliquerFiltre() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        ClasseDto classeFiltre = filtreClasseCombo.getValue();
        filteredData.setPredicate(e -> {
            boolean matchClasse = classeFiltre == null || classeFiltre.getId().equals(e.getIdClasse());
            boolean matchTexte = query.isEmpty()
                    || e.getMatricule().toLowerCase().contains(query)
                    || e.getNom().toLowerCase().contains(query)
                    || e.getPrenom().toLowerCase().contains(query);
            return matchClasse && matchTexte;
        });
        int total = masterData.size();
        int affiches = filteredData.size();
        boolean estFiltre = !query.isEmpty() || classeFiltre != null;
        countPill.setText(estFiltre
                ? affiches + " / " + total + " étudiants"
                : total + (total > 1 ? " étudiants" : " étudiant"));
    }
}
