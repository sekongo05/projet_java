package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.matiere.controller.MatiereController;
import ci.esatic.presentic.matiere.dto.MatiereDto;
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
 * Écran JavaFX de gestion CRUD des matières (Java pur + AtlantaFX).
 */
public class MatiereView extends BorderPane {
    private final MatiereController controller;
    private final ObservableList<MatiereDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<MatiereDto> filteredData = new FilteredList<>(masterData, m -> true);

    private final TableView<MatiereDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Label countPill = new Label("0 matière");
    private final Label modeBadge = new Label("Création");
    private final TextField codeField = new TextField();
    private final TextField libelleField = new TextField();
    private final Button btnEnregistrer = new Button("Enregistrer");
    private final Button btnSupprimer = new Button("Supprimer");
    private MatiereDto selection;

    public MatiereView(MatiereController controller) {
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
        Label titre = new Label("Gestion des matières");
        titre.getStyleClass().add("crud-title");

        Label sousTitre = new Label("Référentiel des enseignements et unités de cours.");
        sousTitre.getStyleClass().add("crud-subtitle");

        VBox titleGroup = new VBox(2, titre, sousTitre);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countPill.getStyleClass().add("count-pill");
        HBox headerRow = new HBox(12, titleGroup, spacer, countPill);
        headerRow.getStyleClass().add("crud-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Rechercher par code ou libellé...");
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

        Label emptyLabel = new Label("Aucune matière trouvée.");
        emptyLabel.getStyleClass().add("crud-empty-label");
        table.setPlaceholder(emptyLabel);

        TableColumn<MatiereDto, String> colCode = new TableColumn<>("Code");
        colCode.setMinWidth(130);
        colCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<MatiereDto, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setMinWidth(250);
        colLibelle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLibelle()));

        table.getColumns().addAll(colCode, colLibelle);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selection = newSel;
            if (newSel != null) {
                codeField.setText(newSel.getCode());
                libelleField.setText(newSel.getLibelle());
            }
            mettreAJourEtatMode();
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(12);
        form.setPrefWidth(330);
        form.getStyleClass().add("crud-form-card");

        Label lblForm = new Label("Détails de la matière");
        lblForm.getStyleClass().add("crud-form-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox formHeader = new HBox(8, lblForm, spacer, modeBadge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        codeField.setPromptText("Ex. POO-JAVA");
        codeField.getStyleClass().add("crud-input");
        codeField.setPrefHeight(38);

        libelleField.setPromptText("Ex. Programmation Orientée Objet Java");
        libelleField.getStyleClass().add("crud-input");
        libelleField.setPrefHeight(38);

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
            btnEnregistrer.setText("Créer la matière");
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
                controller.creerMatiere(codeField.getText(), libelleField.getText());
                Alerts.info("Matière créée", "La matière a été enregistrée avec succès.");
            } else {
                controller.modifierMatiere(selection.getId(), codeField.getText(), libelleField.getText());
                Alerts.info("Matière modifiée", "La matière a été mise à jour.");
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
            Alerts.erreur("Sélection requise", "Veuillez sélectionner une matière à supprimer.");
            return;
        }
        if (Alerts.confirmer("Confirmation", "Supprimer la matière « " + selection.getCode() + " » ?")) {
            try {
                controller.supprimerMatiere(selection.getId());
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
        mettreAJourEtatMode();
    }

    private void rafraichir() {
        masterData.setAll(controller.listerMatieres());
        appliquerFiltre(searchField.getText());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(m -> query.isEmpty()
                || m.getCode().toLowerCase().contains(query)
                || m.getLibelle().toLowerCase().contains(query));
        int total = masterData.size();
        int affiches = filteredData.size();
        countPill.setText(query.isEmpty()
                ? total + (total > 1 ? " matières" : " matière")
                : affiches + " / " + total + " matières");
    }
}
