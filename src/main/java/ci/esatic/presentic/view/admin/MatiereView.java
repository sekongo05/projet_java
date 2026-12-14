package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.matiere.controller.MatiereController;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
    private final TextField codeField = new TextField();
    private final TextField libelleField = new TextField();
    private MatiereDto selection;

    public MatiereView(MatiereController controller) {
        this.controller = controller;
        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Gestion des matières");
        titre.getStyleClass().add("school-title");
        searchField.setPromptText("Rechercher par code ou libellé...");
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

        TableColumn<MatiereDto, String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<MatiereDto, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLibelle()));

        table.getColumns().addAll(colCode, colLibelle);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selection = newSel;
            if (newSel != null) {
                codeField.setText(newSel.getCode());
                libelleField.setText(newSel.getLibelle());
            }
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPrefWidth(300);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;");

        Label lblForm = new Label("Détails de la matière");
        lblForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        codeField.setPromptText("Ex. POO-JAVA");
        libelleField.setPromptText("Ex. Programmation Orientée Objet Java");

        Button btnEnregistrer = new Button("Enregistrer");
        btnEnregistrer.getStyleClass().add(Styles.ACCENT);
        btnEnregistrer.setMaxWidth(Double.MAX_VALUE);
        btnEnregistrer.setOnAction(e -> enregistrer());

        Button btnNouveau = new Button("Nouveau");
        btnNouveau.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnNouveau.setMaxWidth(Double.MAX_VALUE);
        btnNouveau.setOnAction(e -> reinitialiserFormulaire());

        Button btnSupprimer = new Button("Supprimer");
        btnSupprimer.getStyleClass().add(Styles.DANGER);
        btnSupprimer.setMaxWidth(Double.MAX_VALUE);
        btnSupprimer.setOnAction(e -> supprimer());

        HBox actionsSecondaires = new HBox(8, btnNouveau, btnSupprimer);
        HBox.setHgrow(btnNouveau, Priority.ALWAYS);
        HBox.setHgrow(btnSupprimer, Priority.ALWAYS);

        form.getChildren().addAll(
                lblForm,
                new Label("Code *"), codeField,
                new Label("Libellé *"), libelleField,
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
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
    }

    private void rafraichir() {
        masterData.setAll(controller.listerMatieres());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(m -> query.isEmpty()
                || m.getCode().toLowerCase().contains(query)
                || m.getLibelle().toLowerCase().contains(query));
    }
}
