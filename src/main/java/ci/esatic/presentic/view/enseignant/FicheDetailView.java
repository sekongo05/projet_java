package ci.esatic.presentic.view.enseignant;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.appel.controller.HistoriqueController;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.LignePresenceDto;
import ci.esatic.presentic.enums.StatutPresence;
import ci.esatic.presentic.util.Alerts;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.time.format.DateTimeFormatter;

/**
 * Écran JavaFX de visualisation d'une fiche de présence figée et d'export PDF / Excel.
 */
public class FicheDetailView extends BorderPane {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");

    private final HistoriqueController historiqueController;
    private final FicheAppelDto fiche;

    public FicheDetailView(HistoriqueController historiqueController,
                           FicheAppelDto fiche,
                           Runnable onRetour) {
        this.historiqueController = historiqueController;
        this.fiche = fiche;

        setPadding(new Insets(20));

        VBox topBox = new VBox(12);
        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        if (onRetour != null) {
            Button btnRetour = new Button("← Retour à l'historique");
            btnRetour.getStyleClass().add(Styles.BUTTON_OUTLINED);
            btnRetour.setOnAction(e -> onRetour.run());
            actionBar.getChildren().add(btnRetour);
        }

        Label titre = new Label("Fiche de présence #" + fiche.getId());
        titre.getStyleClass().add("school-title");
        actionBar.getChildren().add(titre);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnPdf = new Button("Exporter PDF");
        btnPdf.getStyleClass().add(Styles.ACCENT);
        btnPdf.setOnAction(e -> exporterPdf());

        Button btnExcel = new Button("Exporter Excel (.xlsx)");
        btnExcel.getStyleClass().add(Styles.SUCCESS);
        btnExcel.setOnAction(e -> exporterExcel());

        actionBar.getChildren().addAll(spacer, btnPdf, btnExcel);

        HBox metaCard = new HBox(24);
        metaCard.setPadding(new Insets(12, 16, 12, 16));
        metaCard.setStyle(
                "-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DCE3EC;"
        );
        String seance = fiche.getCreneauHoraire() == null ? "—" : fiche.getCreneauHoraire();
        metaCard.getChildren().addAll(
                new Label("Classe : " + fiche.getClasseLibelle()),
                new Label("Matière : " + fiche.getMatiereLibelle()),
                new Label("Séance : " + seance),
                new Label("Date : " + FORMATTER.format(fiche.getDateHeure())),
                new Label("Présents : " + fiche.getNombrePresents() + "  |  Absents : " + fiche.getNombreAbsents())
        );

        topBox.getChildren().addAll(actionBar, metaCard);
        setTop(topBox);

        TableView<LignePresenceDto> table = creerTable();
        setCenter(table);
        BorderPane.setMargin(table, new Insets(12, 0, 0, 0));
    }

    private TableView<LignePresenceDto> creerTable() {
        TableView<LignePresenceDto> table = new TableView<>();
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LignePresenceDto, String> colMat = new TableColumn<>("Matricule");
        colMat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMatricule()));

        TableColumn<LignePresenceDto, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));

        TableColumn<LignePresenceDto, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrenom()));

        TableColumn<LignePresenceDto, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut().name()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().add(
                        StatutPresence.PRESENT.name().equals(item) ? "badge-present" : "badge-absent"
                );
                setGraphic(badge);
            }
        });

        table.getColumns().addAll(colMat, colNom, colPrenom, colStatut);
        table.setItems(FXCollections.observableArrayList(fiche.getLignes()));
        return table;
    }

    private void exporterPdf() {
        try {
            File fichier = historiqueController.exporterPdf(fiche.getId(), null);
            afficherSuccesExport("PDF", fichier);
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur d'export PDF", ex.getMessage());
        }
    }

    private void exporterExcel() {
        try {
            File fichier = historiqueController.exporterExcel(fiche.getId(), null);
            afficherSuccesExport("Excel", fichier);
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur d'export Excel", ex.getMessage());
        }
    }

    private void afficherSuccesExport(String format, File fichier) {
        String details = "Fiche #" + fiche.getId() + " — " + fiche.getClasseLibelle()
                + " (" + fiche.getMatiereLibelle() + ")"
                + "\nFichier : " + fichier.getName();
        Alerts.infoFichier(
                "Export " + format,
                "Export " + format + " généré avec succès",
                details,
                fichier
        );
    }
}
