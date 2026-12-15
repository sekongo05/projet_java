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
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
    private final Label countPill = new Label("0 enseignant");
    private final Label modeBadge = new Label("Création");
    private final TextField nomField = new TextField();
    private final TextField prenomField = new TextField();
    private final TextField loginField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField emailField = new TextField();
    private final TextField telephoneField = new TextField();
    private final Button btnEnregistrer = new Button("Enregistrer");
    private final Button btnSupprimer = new Button("Supprimer");
    private EnseignantDto selection;

    public EnseignantView(EnseignantController controller) {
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
        Label titre = new Label("Gestion des enseignants");
        titre.getStyleClass().add("crud-title");

        Label sousTitre = new Label("Gérez les comptes et coordonnées du corps enseignant.");
        sousTitre.getStyleClass().add("crud-subtitle");

        VBox titleGroup = new VBox(2, titre, sousTitre);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countPill.getStyleClass().add("count-pill");
        HBox headerRow = new HBox(12, titleGroup, spacer, countPill);
        headerRow.getStyleClass().add("crud-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Rechercher par nom, prénom, login ou email...");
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

        Label emptyLabel = new Label("Aucun enseignant trouvé.");
        emptyLabel.getStyleClass().add("crud-empty-label");
        table.setPlaceholder(emptyLabel);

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
            mettreAJourEtatMode();
        });
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(11);
        form.setPrefWidth(340);
        form.getStyleClass().add("crud-form-card");

        Label lblForm = new Label("Détails de l'enseignant");
        lblForm.getStyleClass().add("crud-form-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox formHeader = new HBox(8, lblForm, spacer, modeBadge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        preparerChamp(nomField, "Ex. KOUASSI");
        preparerChamp(prenomField, "Ex. Yao");
        preparerChamp(loginField, "Ex. kouassi");
        preparerChamp(passwordField, "Min. 6 caractères");
        preparerChamp(emailField, "Ex. kouassi@esatic.ci");
        preparerChamp(telephoneField, "Ex. +225 07 00 00 00 00");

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
                identiteRow,
                creerChamp("Identifiant (login) *", loginField),
                creerChamp("Mot de passe", passwordField),
                creerChamp("Email", emailField),
                creerChamp("Téléphone", telephoneField),
                btnEnregistrer,
                actionsSecondaires
        );
        return form;
    }

    private void preparerChamp(TextField champ, String prompt) {
        champ.setPromptText(prompt);
        champ.getStyleClass().add("crud-input");
        champ.setPrefHeight(36);
    }

    private VBox creerChamp(String libelle, TextField champ) {
        Label lbl = new Label(libelle);
        lbl.getStyleClass().add("crud-field-label");
        return new VBox(4, lbl, champ);
    }

    private void mettreAJourEtatMode() {
        modeBadge.getStyleClass().removeAll("mode-badge-create", "mode-badge-edit");
        if (selection == null) {
            modeBadge.setText("Création");
            modeBadge.getStyleClass().add("mode-badge-create");
            btnEnregistrer.setText("Créer l'enseignant");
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
        mettreAJourEtatMode();
    }

    private void rafraichir() {
        masterData.setAll(controller.listerEnseignants());
        appliquerFiltre(searchField.getText());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(e -> query.isEmpty()
                || e.getNom().toLowerCase().contains(query)
                || e.getPrenom().toLowerCase().contains(query)
                || e.getLogin().toLowerCase().contains(query)
                || (e.getEmail() != null && e.getEmail().toLowerCase().contains(query)));
        int total = masterData.size();
        int affiches = filteredData.size();
        countPill.setText(query.isEmpty()
                ? total + (total > 1 ? " enseignants" : " enseignant")
                : affiches + " / " + total + " enseignants");
    }
}
