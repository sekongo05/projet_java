package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.affectation.controller.AffectationController;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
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
    private final ComboBox<ClasseDto> classeCombo = new ComboBox<>();
    private final ComboBox<MatiereDto> matiereCombo = new ComboBox<>();
    private final ComboBox<EnseignantDto> enseignantCombo = new ComboBox<>();

    public AffectationView(AffectationController controller) {
        this.controller = controller;
        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Affectations Enseignant / Matière / Classe");
        titre.getStyleClass().add("school-title");
        searchField.setPromptText("Filtrer par classe, matière ou enseignant...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre(newVal));
        topBox.getChildren().addAll(titre, searchField);
        setTop(topBox);

        configurerTable();
        setCenter(table);
        BorderPane.setMargin(table, new Insets(12, 16, 0, 0));

        setRight(creerFormulaire());
        BorderPane.setMargin(getRight(), new Insets(12, 0, 0, 0));

        rafraichir();
    }

    private void configurerTable() {
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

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
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPrefWidth(320);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;");

        Label lblForm = new Label("Nouvelle affectation");
        lblForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        classeCombo.setPromptText("Sélectionner une classe");
        classeCombo.setMaxWidth(Double.MAX_VALUE);

        matiereCombo.setPromptText("Sélectionner une matière");
        matiereCombo.setMaxWidth(Double.MAX_VALUE);

        enseignantCombo.setPromptText("Sélectionner un enseignant");
        enseignantCombo.setMaxWidth(Double.MAX_VALUE);

        Label regle = new Label("Une matière ne peut être attribuée qu'à un seul enseignant actif par classe.");
        regle.setWrapText(true);
        regle.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 11px;");

        Button btnAffecter = new Button("Affecter");
        btnAffecter.getStyleClass().add(Styles.ACCENT);
        btnAffecter.setMaxWidth(Double.MAX_VALUE);
        btnAffecter.setOnAction(e -> affecter());

        Button btnSupprimer = new Button("Retirer la sélection");
        btnSupprimer.getStyleClass().add(Styles.DANGER);
        btnSupprimer.setMaxWidth(Double.MAX_VALUE);
        btnSupprimer.setOnAction(e -> supprimer());

        form.getChildren().addAll(
                lblForm,
                new Label("Classe *"), classeCombo,
                new Label("Matière *"), matiereCombo,
                new Label("Enseignant *"), enseignantCombo,
                regle,
                btnAffecter,
                btnSupprimer
        );
        return form;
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
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(a -> query.isEmpty()
                || (a.getClasseCode() != null && a.getClasseCode().toLowerCase().contains(query))
                || (a.getClasseLibelle() != null && a.getClasseLibelle().toLowerCase().contains(query))
                || (a.getMatiereLibelle() != null && a.getMatiereLibelle().toLowerCase().contains(query))
                || (a.getEnseignantNomComplet() != null
                && a.getEnseignantNomComplet().toLowerCase().contains(query)));
    }
}
