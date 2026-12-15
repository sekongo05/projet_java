package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.classe.controller.ClasseController;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Écran JavaFX de gestion CRUD des classes (Java pur + AtlantaFX).
 */
public class ClasseView extends BorderPane {
    private final ClasseController controller;
    private final ObservableList<ClasseDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<ClasseDto> filteredData = new FilteredList<>(masterData, c -> true);

    private final TableView<ClasseDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Label countPill = new Label("0 classe");
    private final Label modeBadge = new Label("Création");
    private final TextField codeField = new TextField();
    private final TextField libelleField = new TextField();
    private final TextField anneeField = new TextField();
    private final Button btnEnregistrer = new Button("Enregistrer");
    private final Button btnSupprimer = new Button("Supprimer");
    private ClasseDto selection;

    public ClasseView(ClasseController controller) {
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
        Label titre = new Label("Gestion des classes");
        titre.getStyleClass().add("crud-title");

        Label sousTitre = new Label("Créez et organisez les promotions et années académiques.");
        sousTitre.getStyleClass().add("crud-subtitle");

        VBox titleGroup = new VBox(2, titre, sousTitre);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countPill.getStyleClass().add("count-pill");
        HBox headerRow = new HBox(12, titleGroup, spacer, countPill);
        headerRow.getStyleClass().add("crud-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Rechercher par code, libellé ou année...");
        searchField.getStyleClass().add("crud-input");
        searchField.setPrefHeight(38);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre(newVal));
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button btnEffacer = new Button("Effacer");
        btnEffacer.getStyleClass().add("crud-secondary-btn");
        btnEffacer.setOnAction(e -> searchField.clear());

        HBox toolbar = new HBox(10, searchField, btnEffacer);
        toolbar.getStyleClass().add("crud-toolbar");
        toolbar.setAlignment(Pos.CENTER_LEFT);

        return new VBox(12, headerRow, toolbar);
    }

    private void configurerTable() {
        table.getStyleClass().addAll(Styles.STRIPED, "crud-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(38);

        Label emptyLabel = new Label("Aucune classe trouvée.");
        emptyLabel.getStyleClass().add("crud-empty-label");
        table.setPlaceholder(emptyLabel);

        TableColumn<ClasseDto, String> colCode = new TableColumn<>("Code");
        colCode.setMinWidth(110);
        colCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<ClasseDto, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setMinWidth(200);
        colLibelle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLibelle()));

        TableColumn<ClasseDto, String> colAnnee = new TableColumn<>("Année académique");
        colAnnee.setMinWidth(140);
        colAnnee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAnneeAcademique()));

        table.getColumns().addAll(colCode, colLibelle, colAnnee);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selection = newSel;
            if (newSel != null) {
                codeField.setText(newSel.getCode());
                libelleField.setText(newSel.getLibelle());
                anneeField.setText(newSel.getAnneeAcademique());
            }
            mettreAJourEtatMode();
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(12);
        form.setPrefWidth(330);
        form.getStyleClass().add("crud-form-card");

        Label lblForm = new Label("Détails de la classe");
        lblForm.getStyleClass().add("crud-form-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox formHeader = new HBox(8, lblForm, spacer, modeBadge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        codeField.setPromptText("Ex. L3-DASI");
        codeField.getStyleClass().add("crud-input");
        codeField.setPrefHeight(38);

        libelleField.setPromptText("Ex. Licence 3 DASI");
        libelleField.getStyleClass().add("crud-input");
        libelleField.setPrefHeight(38);

        anneeField.setPromptText("Ex. 2026-2027");
        anneeField.getStyleClass().add("crud-input");
        anneeField.setPrefHeight(38);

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
                creerChamp("Code *", codeField),
                creerChamp("Libellé *", libelleField),
                creerChamp("Année académique *", anneeField),
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
    }

    private VBox creerChamp(String libelle, TextField champ) {
        Label lbl = new Label(libelle);
        lbl.getStyleClass().add("crud-field-label");
        return new VBox(5, lbl, champ);
    }

    private void mettreAJourEtatMode() {
        modeBadge.getStyleClass().removeAll("mode-badge-create", "mode-badge-edit");
        if (selection == null) {
            modeBadge.setText("Création");
            modeBadge.getStyleClass().add("mode-badge-create");
            btnEnregistrer.setText("Créer la classe");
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
            if (selection == null) {
                controller.creerClasse(codeField.getText(), libelleField.getText(), anneeField.getText());
                Alerts.info("Classe créée", "La classe a été enregistrée avec succès.");
            } else {
                controller.modifierClasse(
                        selection.getId(),
                        codeField.getText(),
                        libelleField.getText(),
                        anneeField.getText()
                );
                Alerts.info("Classe modifiée", "La classe a été mise à jour.");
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
            Alerts.erreur("Sélection requise", "Veuillez sélectionner une classe à supprimer.");
            return;
        }
        if (Alerts.confirmer("Confirmation", "Supprimer la classe « " + selection.getCode() + " » ?")) {
            try {
                controller.supprimerClasse(selection.getId());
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
        codeField.clear();
        libelleField.clear();
        anneeField.clear();
        mettreAJourEtatMode();
    }

    private void rafraichir() {
        masterData.setAll(controller.listerClasses());
        appliquerFiltre(searchField.getText());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(c -> query.isEmpty()
                || c.getCode().toLowerCase().contains(query)
                || c.getLibelle().toLowerCase().contains(query)
                || c.getAnneeAcademique().toLowerCase().contains(query));
        int total = masterData.size();
        int affiches = filteredData.size();
        countPill.setText(query.isEmpty()
                ? total + (total > 1 ? " classes" : " classe")
                : affiches + " / " + total + " classes");
    }
}
