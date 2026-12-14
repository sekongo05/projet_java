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
 * Écran JavaFX de gestion CRUD des classes (Java pur + AtlantaFX).
 */
public class ClasseView extends BorderPane {
    private final ClasseController controller;
    private final ObservableList<ClasseDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<ClasseDto> filteredData = new FilteredList<>(masterData, c -> true);

    private final TableView<ClasseDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final TextField codeField = new TextField();
    private final TextField libelleField = new TextField();
    private final TextField anneeField = new TextField();
    private ClasseDto selection;

    public ClasseView(ClasseController controller) {
        this.controller = controller;
        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Gestion des classes");
        titre.getStyleClass().add("school-title");
        searchField.setPromptText("Rechercher par code, libellé ou année...");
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

        TableColumn<ClasseDto, String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<ClasseDto, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLibelle()));

        TableColumn<ClasseDto, String> colAnnee = new TableColumn<>("Année académique");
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
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPrefWidth(300);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;");

        Label lblForm = new Label("Détails de la classe");
        lblForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        codeField.setPromptText("Ex. L3-DASI");
        libelleField.setPromptText("Ex. Licence 3 DASI");
        anneeField.setPromptText("Ex. 2026-2027");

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
                new Label("Année académique *"), anneeField,
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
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
    }

    private void rafraichir() {
        masterData.setAll(controller.listerClasses());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(c -> query.isEmpty()
                || c.getCode().toLowerCase().contains(query)
                || c.getLibelle().toLowerCase().contains(query)
                || c.getAnneeAcademique().toLowerCase().contains(query));
    }
}
