package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.enseignant.controller.EnseignantController;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Écran JavaFX de gestion des enseignants (Java pur + AtlantaFX).
 */
public class EnseignantView extends BorderPane {
    private final EnseignantController controller;
    private final ObservableList<EnseignantDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<EnseignantDto> filteredData = new FilteredList<>(masterData, e -> true);

    private final TableView<EnseignantDto> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final TextField nomField = new TextField();
    private final TextField prenomField = new TextField();
    private final TextField loginField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField emailField = new TextField();
    private final TextField telephoneField = new TextField();
    private EnseignantDto selection;

    public EnseignantView(EnseignantController controller) {
        this.controller = controller;
        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Gestion des enseignants");
        titre.getStyleClass().add("school-title");
        searchField.setPromptText("Rechercher par nom, prénom, login ou email...");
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

        TableColumn<EnseignantDto, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));

        TableColumn<EnseignantDto, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrenom()));

        TableColumn<EnseignantDto, String> colLogin = new TableColumn<>("Login");
        colLogin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLogin()));

        TableColumn<EnseignantDto, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getEmail() == null ? "" : data.getValue().getEmail()
        ));

        TableColumn<EnseignantDto, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTelephone() == null ? "" : data.getValue().getTelephone()
        ));

        table.getColumns().addAll(colNom, colPrenom, colLogin, colEmail, colTel);
        table.setItems(filteredData);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            selection = newSel;
            if (newSel != null) {
                nomField.setText(newSel.getNom());
                prenomField.setText(newSel.getPrenom());
                loginField.setText(newSel.getLogin());
                emailField.setText(newSel.getEmail() == null ? "" : newSel.getEmail());
                telephoneField.setText(newSel.getTelephone() == null ? "" : newSel.getTelephone());
                passwordField.clear();
                passwordField.setPromptText("Laisser vide pour conserver");
            }
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(8);
        form.setPrefWidth(310);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;");

        Label lblForm = new Label("Détails de l'enseignant");
        lblForm.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        nomField.setPromptText("Ex. KOUASSI");
        prenomField.setPromptText("Ex. Yao");
        loginField.setPromptText("Ex. kouassi");
        passwordField.setPromptText("Min. 6 caractères");
        emailField.setPromptText("Ex. kouassi@esatic.ci");
        telephoneField.setPromptText("Ex. +225 07 00 00 00 00");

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
                new Label("Nom *"), nomField,
                new Label("Prénom *"), prenomField,
                new Label("Identifiant (login) *"), loginField,
                new Label("Mot de passe"), passwordField,
                new Label("Email"), emailField,
                new Label("Téléphone"), telephoneField,
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
    }

    private void enregistrer() {
        try {
            if (selection == null) {
                controller.creerEnseignant(
                        nomField.getText(),
                        prenomField.getText(),
                        loginField.getText(),
                        passwordField.getText(),
                        emailField.getText(),
                        telephoneField.getText()
                );
                Alerts.info("Enseignant créé", "L'enseignant a été enregistré avec succès.");
            } else {
                controller.modifierEnseignant(
                        selection.getId(),
                        nomField.getText(),
                        prenomField.getText(),
                        loginField.getText(),
                        passwordField.getText(),
                        emailField.getText(),
                        telephoneField.getText()
                );
                Alerts.info("Enseignant modifié", "Les informations de l'enseignant ont été mises à jour.");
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
            Alerts.erreur("Sélection requise", "Veuillez sélectionner un enseignant à supprimer.");
            return;
        }
        if (Alerts.confirmer("Confirmation", "Supprimer l'enseignant « " + selection.getNomComplet() + " » ?")) {
            try {
                controller.supprimerEnseignant(selection.getId());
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
        nomField.clear();
        prenomField.clear();
        loginField.clear();
        passwordField.clear();
        passwordField.setPromptText("Min. 6 caractères");
        emailField.clear();
        telephoneField.clear();
    }

    private void rafraichir() {
        masterData.setAll(controller.listerEnseignants());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(e -> query.isEmpty()
                || e.getNom().toLowerCase().contains(query)
                || e.getPrenom().toLowerCase().contains(query)
                || e.getLogin().toLowerCase().contains(query)
                || (e.getEmail() != null && e.getEmail().toLowerCase().contains(query)));
    }
}
