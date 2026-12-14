package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.etudiant.controller.EtudiantController;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.etudiant.dto.EtudiantDto;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
    private final TextField matriculeField = new TextField();
    private final TextField nomField = new TextField();
    private final TextField prenomField = new TextField();
    private final ComboBox<ClasseDto> classeCombo = new ComboBox<>();
    private EtudiantDto selection;

    public EtudiantView(EtudiantController controller) {
        this.controller = controller;
        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Gestion des étudiants");
        titre.getStyleClass().add("school-title");

        searchField.setPromptText("Rechercher par matricule, nom ou prénom...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre());

        filtreClasseCombo.setPromptText("Toutes les classes");
        filtreClasseCombo.setPrefWidth(260);
        filtreClasseCombo.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre());

        Button btnToutesClasses = new Button("Toutes");
        btnToutesClasses.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnToutesClasses.setOnAction(e -> filtreClasseCombo.setValue(null));

        HBox filterBar = new HBox(10, searchField, filtreClasseCombo, btnToutesClasses);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        topBox.getChildren().addAll(titre, filterBar);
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

        TableColumn<EtudiantDto, String> colMat = new TableColumn<>("Matricule");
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
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setPrefWidth(310);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;");

        Label lblForm = new Label("Détails de l'étudiant");
        lblForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        matriculeField.setPromptText("Ex. ETU-2026-001");
        nomField.setPromptText("Ex. DIALLO");
        prenomField.setPromptText("Ex. Aminata");
        classeCombo.setPromptText("Choisir une classe");
        classeCombo.setMaxWidth(Double.MAX_VALUE);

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
                new Label("Matricule *"), matriculeField,
                new Label("Nom *"), nomField,
                new Label("Prénom *"), prenomField,
                new Label("Classe *"), classeCombo,
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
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
    }
}
