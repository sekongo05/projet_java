package ci.esatic.presentic.view.enseignant;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.appel.controller.AppelController;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.LigneAppelDto;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Écran JavaFX de prise d'appel avec cases à cocher (non cochées = absents par défaut).
 */
public class AppelView extends BorderPane {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");

    private final AppelController appelController;
    private final Consumer<FicheAppelDto> onAppelEnregistre;

    private final ComboBox<AffectationDto> affectationCombo = new ComboBox<>();
    private final ComboBox<String> creneauCombo = new ComboBox<>();
    private final ObservableList<LigneAppelDto> etudiants = FXCollections.observableArrayList();
    private final TableView<LigneAppelDto> table = new TableView<>();
    private final Label resumeLabel = new Label("Sélectionnez une classe et une matière pour charger la liste.");

    public AppelView(AppelController appelController, Consumer<FicheAppelDto> onAppelEnregistre) {
        this(appelController, onAppelEnregistre, null);
    }

    public AppelView(AppelController appelController,
                     Consumer<FicheAppelDto> onAppelEnregistre,
                     AffectationDto affectationInitiale) {
        this.appelController = appelController;
        this.onAppelEnregistre = onAppelEnregistre;

        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Effectuer un appel");
        titre.getStyleClass().add("school-title");

        affectationCombo.setPromptText("Choisir une classe et une matière...");
        affectationCombo.setPrefWidth(420);
        affectationCombo.getItems().setAll(appelController.listerMesAffectations());
        affectationCombo.valueProperty().addListener((obs, oldVal, newVal) -> chargerEtudiants(newVal));
        if (affectationInitiale != null) {
            affectationCombo.getItems().stream()
                    .filter(a -> Objects.equals(a.getId(), affectationInitiale.getId()))
                    .findFirst()
                    .ifPresent(affectationCombo::setValue);
        }

        creneauCombo.setPromptText("Créneau de la séance...");
        creneauCombo.setPrefWidth(190);
        creneauCombo.getItems().setAll(appelController.listerCreneaux());
        if (!creneauCombo.getItems().isEmpty()) {
            creneauCombo.getSelectionModel().selectFirst();
        }

        Button btnToutCocher = new Button("Tout cocher");
        btnToutCocher.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnToutCocher.setOnAction(e -> toutCocher(true));

        Button btnToutDecocher = new Button("Tout décocher");
        btnToutDecocher.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnToutDecocher.setOnAction(e -> toutCocher(false));

        HBox toolbar = new HBox(10, affectationCombo, creneauCombo, btnToutCocher, btnToutDecocher);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        resumeLabel.setStyle("-fx-text-fill: #5C6B7A;");
        topBox.getChildren().addAll(titre, toolbar, resumeLabel);
        setTop(topBox);

        configurerTable();
        setCenter(table);
        BorderPane.setMargin(table, new Insets(12, 0, 12, 0));

        HBox bottomBar = new HBox(10);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        Label note = new Label("Les étudiants non cochés seront enregistrés comme absents.");
        note.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnValider = new Button("Valider l'appel");
        btnValider.getStyleClass().add(Styles.ACCENT);
        btnValider.setOnAction(e -> validerAppel());

        bottomBar.getChildren().addAll(note, spacer, btnValider);
        setBottom(bottomBar);
    }

    private void configurerTable() {
        table.setEditable(true);
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneAppelDto, Boolean> colPresent = new TableColumn<>("Présent");
        colPresent.setEditable(true);
        colPresent.setMaxWidth(90);
        colPresent.setCellValueFactory(data -> {
            LigneAppelDto ligne = data.getValue();
            SimpleBooleanProperty prop = new SimpleBooleanProperty(ligne.isPresent());
            prop.addListener((obs, oldVal, newVal) -> {
                ligne.setPresent(newVal);
                mettreAJourResume();
            });
            return prop;
        });
        colPresent.setCellFactory(CheckBoxTableCell.forTableColumn(colPresent));

        TableColumn<LigneAppelDto, String> colMat = new TableColumn<>("Matricule");
        colMat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMatricule()));

        TableColumn<LigneAppelDto, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));

        TableColumn<LigneAppelDto, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrenom()));

        table.getColumns().addAll(colPresent, colMat, colNom, colPrenom);
        table.setItems(etudiants);
    }

    private void chargerEtudiants(AffectationDto affectation) {
        if (affectation == null) {
            etudiants.clear();
            resumeLabel.setText("Sélectionnez une classe et une matière pour charger la liste.");
            return;
        }
        try {
            etudiants.setAll(appelController.listerEtudiants(affectation.getId()));
            mettreAJourResume();
        } catch (MetierException ex) {
            Alerts.erreur("Accès refusé", ex.getMessage());
        }
    }

    private void toutCocher(boolean present) {
        for (LigneAppelDto ligne : etudiants) {
            ligne.setPresent(present);
        }
        table.refresh();
        mettreAJourResume();
    }

    private void mettreAJourResume() {
        long presents = etudiants.stream().filter(LigneAppelDto::isPresent).count();
        long absents = etudiants.size() - presents;
        resumeLabel.setText("Effectif : " + etudiants.size()
                + "   |   Présents cochés : " + presents
                + "   |   Absents : " + absents);
    }

    private void validerAppel() {
        AffectationDto affectation = affectationCombo.getValue();
        if (affectation == null) {
            Alerts.erreur("Sélection requise", "Veuillez sélectionner une classe et une matière.");
            return;
        }
        List<Integer> idsPresents = etudiants.stream()
                .filter(LigneAppelDto::isPresent)
                .map(LigneAppelDto::getIdEtudiant)
                .toList();
        int nbPresents = idsPresents.size();
        int nbAbsents = etudiants.size() - nbPresents;

        String creneau = creneauCombo.getValue();
        String creneauAffichage = (creneau == null || creneau.isBlank()) ? "—" : creneau;
        String avertissement = nbPresents == 0
                ? "\n\nAttention : aucun étudiant n'est coché comme présent."
                : "";
        boolean confirme = Alerts.confirmer(
                "Confirmation d'enregistrement",
                "Enregistrer la fiche d'appel ?",
                "Cours : " + affectation.getClasseCode() + " — " + affectation.getMatiereLibelle()
                        + "\nSéance : " + creneauAffichage
                        + "\nEffectif : " + etudiants.size() + " étudiant(s)"
                        + "\nPrésents cochés : " + nbPresents
                        + "\nAbsents : " + nbAbsents
                        + avertissement
        );
        if (!confirme) {
            return;
        }

        try {
            FicheAppelDto fiche = appelController.validerAppel(affectation.getId(), idsPresents, creneau);
            int total = fiche.getNombrePresents() + fiche.getNombreAbsents();
            String taux = total == 0 ? "—" : String.format("%.1f %%", (fiche.getNombrePresents() * 100.0) / total);
            String date = fiche.getDateHeure() != null ? fiche.getDateHeure().format(DATE_FORMATTER) : "";
            String seance = fiche.getCreneauHoraire() == null ? "—" : fiche.getCreneauHoraire();
            Alerts.info(
                    "Appel enregistré",
                    "Fiche d'appel #" + fiche.getId() + " enregistrée avec succès",
                    "Cours : " + fiche.getClasseLibelle() + " — " + fiche.getMatiereLibelle()
                            + "\nSéance : " + seance
                            + "\nDate : " + date
                            + "\nPrésents : " + fiche.getNombrePresents()
                            + "  |  Absents : " + fiche.getNombreAbsents()
                            + "\nTaux de présence : " + taux
            );
            if (onAppelEnregistre != null) {
                onAppelEnregistre.accept(fiche);
            }
        } catch (MetierException ex) {
            Alerts.erreur("Validation impossible", ex.getMessage());
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur d'enregistrement", "L'appel n'a pas pu être enregistré : " + ex.getMessage());
        }
    }
}
