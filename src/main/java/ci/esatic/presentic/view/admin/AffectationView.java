package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.affectation.controller.AffectationController;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.matiere.dto.MatiereDto;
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

/**
 * Écran JavaFX d'affectation d'un enseignant à une matière dans une classe (Java pur + AtlantaFX).
 */
public class AffectationView extends BorderPane {
    private final AffectationController controller;
    private final ObservableList<AffectationDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<AffectationDto> filteredData = new FilteredList<>(masterData, a -> true);

    private final TableView<AffectationDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final Label countPill = new Label("0 affectation");
    private final ComboBox<ClasseDto> classeCombo = new ComboBox<>();
    private final ComboBox<MatiereDto> matiereCombo = new ComboBox<>();
    private final ComboBox<EnseignantDto> enseignantCombo = new ComboBox<>();
    private final Button btnSupprimer = new Button("Retirer la sélection");

    public AffectationView(AffectationController controller) {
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
    }

    private VBox creerEntete() {
        Label titre = new Label("Affectations de cours");
        titre.getStyleClass().add("crud-title");

        Label sousTitre = new Label("Attribuez chaque matière d'une classe à son enseignant référent.");
        sousTitre.getStyleClass().add("crud-subtitle");

        VBox titleGroup = new VBox(2, titre, sousTitre);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countPill.getStyleClass().add("count-pill");
        HBox headerRow = new HBox(12, titleGroup, spacer, countPill);
        headerRow.getStyleClass().add("crud-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Filtrer par classe, matière ou enseignant...");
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

        Label emptyLabel = new Label("Aucune affectation trouvée.");
        emptyLabel.getStyleClass().add("crud-empty-label");
        table.setPlaceholder(emptyLabel);

        TableColumn<AffectationDto, String> colClasse = new TableColumn<>("Classe");
        colClasse.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getClasseCode() + " — " + data.getValue().getClasseLibelle()
        ));

        TableColumn<AffectationDto, String> colMatiere = new TableColumn<>("Matière");
        colMatiere.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMatiereCode() + " — " + data.getValue().getMatiereLibelle()
        ));

        TableColumn<AffectationDto, String> colEnseignant = new TableColumn<>("Enseignant");
        colEnseignant.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEnseignantNomComplet()
        ));

        table.getColumns().addAll(colClasse, colMatiere, colEnseignant);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) ->
                btnSupprimer.setDisable(newSel == null)
        );
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(12);
        form.setPrefWidth(340);
        form.getStyleClass().add("crud-form-card");

        Label lblForm = new Label("Nouvelle affectation");
        lblForm.getStyleClass().add("crud-form-title");
        Label badge = new Label("Attribution");
        badge.getStyleClass().add("mode-badge-create");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox formHeader = new HBox(8, lblForm, spacer, badge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        classeCombo.setPromptText("Sélectionner une classe");
        classeCombo.setMaxWidth(Double.MAX_VALUE);
        classeCombo.setPrefHeight(38);

        matiereCombo.setPromptText("Sélectionner une matière");
        matiereCombo.setMaxWidth(Double.MAX_VALUE);
        matiereCombo.setPrefHeight(38);

        enseignantCombo.setPromptText("Sélectionner un enseignant");
        enseignantCombo.setMaxWidth(Double.MAX_VALUE);
        enseignantCombo.setPrefHeight(38);

        Label regle = new Label("Règle : une matière ne peut être attribuée qu'à un seul enseignant actif par classe.");
        regle.setWrapText(true);
        regle.setMaxWidth(Double.MAX_VALUE);
        regle.getStyleClass().add("crud-info-banner");

        Button btnAffecter = new Button("Créer l'affectation");
        btnAffecter.getStyleClass().add("crud-primary-btn");
        btnAffecter.setMaxWidth(Double.MAX_VALUE);
        btnAffecter.setOnAction(e -> affecter());

        btnSupprimer.getStyleClass().add("crud-danger-btn");
        btnSupprimer.setMaxWidth(Double.MAX_VALUE);
        btnSupprimer.setDisable(true);
        btnSupprimer.setOnAction(e -> supprimer());

        form.getChildren().addAll(
                formHeader,
                creerChamp("Classe *", classeCombo),
                creerChamp("Matière *", matiereCombo),
                creerChamp("Enseignant *", enseignantCombo),
                regle,
                btnAffecter,
                btnSupprimer
        );
        return form;
    }

    private VBox creerChamp(String libelle, Control champ) {
        Label lbl = new Label(libelle);
        lbl.getStyleClass().add("crud-field-label");
        return new VBox(5, lbl, champ);
    }

    private void affecter() {
        try {
            ClasseDto classe = classeCombo.getValue();
            MatiereDto matiere = matiereCombo.getValue();
            EnseignantDto enseignant = enseignantCombo.getValue();
            controller.affecter(
                    classe != null ? classe.getId() : null,
                    matiere != null ? matiere.getId() : null,
                    enseignant != null ? enseignant.getId() : null
            );
            Alerts.info("Affectation enregistrée", "L'enseignant a été affecté à cette matière.");
            classeCombo.setValue(null);
            matiereCombo.setValue(null);
            enseignantCombo.setValue(null);
            rafraichir();
        } catch (MetierException ex) {
            Alerts.erreur("Affectation refusée", ex.getMessage());
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur technique", ex.getMessage());
        }
    }

    private void supprimer() {
        AffectationDto selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Alerts.erreur("Sélection requise", "Veuillez sélectionner une affectation à retirer.");
            return;
        }
        String msg = "Retirer l'affectation " + selection.getClasseCode() + " / " + selection.getMatiereLibelle() + " ?";
        if (Alerts.confirmer("Confirmation", msg)) {
            try {
                controller.supprimerAffectation(selection.getId());
                rafraichir();
            } catch (RuntimeException ex) {
                Alerts.erreur("Suppression impossible", ex.getMessage());
            }
        }
    }

    private void rafraichir() {
        classeCombo.getItems().setAll(controller.listerClasses());
        matiereCombo.getItems().setAll(controller.listerMatieres());
        enseignantCombo.getItems().setAll(controller.listerEnseignantsActifs());
        masterData.setAll(controller.listerAffectations());
        appliquerFiltre(searchField.getText());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(a -> query.isEmpty()
                || (a.getClasseCode() != null && a.getClasseCode().toLowerCase().contains(query))
                || (a.getClasseLibelle() != null && a.getClasseLibelle().toLowerCase().contains(query))
                || (a.getMatiereLibelle() != null && a.getMatiereLibelle().toLowerCase().contains(query))
                || (a.getEnseignantNomComplet() != null
                && a.getEnseignantNomComplet().toLowerCase().contains(query)));
        int total = masterData.size();
        int affiches = filteredData.size();
        countPill.setText(query.isEmpty()
                ? total + (total > 1 ? " affectations" : " affectation")
                : affiches + " / " + total + " affectations");
    }
}
