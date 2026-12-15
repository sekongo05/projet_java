package ci.esatic.presentic.view.enseignant;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.appel.controller.HistoriqueController;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.FicheAppelResumeDto;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Écran JavaFX de consultation de l'historique des appels (Java pur + AtlantaFX).
 */
public class HistoriqueView extends BorderPane {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final HistoriqueController historiqueController;
    private final Consumer<FicheAppelDto> onConsulterFiche;
    private final ObservableList<FicheAppelResumeDto> masterData = FXCollections.observableArrayList();
    private final FilteredList<FicheAppelResumeDto> filteredData = new FilteredList<>(masterData, f -> true);

    private final TableView<FicheAppelResumeDto> table = new TableView<>();
    private final TextField searchField = new TextField();

    public HistoriqueView(HistoriqueController historiqueController,
                          Consumer<FicheAppelDto> onConsulterFiche) {
        this.historiqueController = historiqueController;
        this.onConsulterFiche = onConsulterFiche;

        setPadding(new Insets(20));

        VBox topBox = new VBox(10);
        Label titre = new Label("Historique de mes appels");
        titre.getStyleClass().add("school-title");

        searchField.setPromptText("Filtrer par classe, matière ou date (jj/mm/aaaa)...");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltre(newVal));

        Button btnOuvrir = new Button("Voir le détail / Exporter");
        btnOuvrir.getStyleClass().add(Styles.ACCENT);
        btnOuvrir.setOnAction(e -> ouvrirSelection());

        HBox bar = new HBox(10, searchField, btnOuvrir);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        bar.setAlignment(Pos.CENTER_LEFT);

        topBox.getChildren().addAll(titre, bar);
        setTop(topBox);

        configurerTable();
        setCenter(table);
        BorderPane.setMargin(table, new Insets(12, 0, 0, 0));

        rafraichir();
    }

    private void configurerTable() {
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<FicheAppelResumeDto, String> colDate = new TableColumn<>("Date / Heure");
        colDate.setCellValueFactory(d -> new SimpleStringProperty(FORMATTER.format(d.getValue().getDateHeure())));

        TableColumn<FicheAppelResumeDto, String> colCreneau = new TableColumn<>("Séance");
        colCreneau.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCreneauHoraire() == null ? "—" : d.getValue().getCreneauHoraire()
        ));

        TableColumn<FicheAppelResumeDto, String> colClasse = new TableColumn<>("Classe");
        colClasse.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClasseLibelle()));

        TableColumn<FicheAppelResumeDto, String> colMatiere = new TableColumn<>("Matière");
        colMatiere.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMatiereLibelle()));

        TableColumn<FicheAppelResumeDto, String> colPresents = new TableColumn<>("Présents");
        colPresents.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getNombrePresents())
        ));

        TableColumn<FicheAppelResumeDto, String> colAbsents = new TableColumn<>("Absents");
        colAbsents.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getNombreAbsents())
        ));

        table.getColumns().addAll(colDate, colCreneau, colClasse, colMatiere, colPresents, colAbsents);
        table.setItems(filteredData);
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                ouvrirSelection();
            }
        });
    }

    private void ouvrirSelection() {
        FicheAppelResumeDto selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Alerts.erreur("Sélection requise", "Veuillez sélectionner une fiche d'appel.");
            return;
        }
        try {
            FicheAppelDto detail = historiqueController.consulterFiche(selection.getId());
            if (onConsulterFiche != null) {
                onConsulterFiche.accept(detail);
            }
        } catch (MetierException ex) {
            Alerts.erreur("Consultation impossible", ex.getMessage());
        }
    }

    private void rafraichir() {
        masterData.setAll(historiqueController.listerHistorique());
    }

    private void appliquerFiltre(String filtre) {
        String query = filtre == null ? "" : filtre.trim().toLowerCase();
        filteredData.setPredicate(f -> query.isEmpty()
                || f.getClasseLibelle().toLowerCase().contains(query)
                || f.getMatiereLibelle().toLowerCase().contains(query)
                || FORMATTER.format(f.getDateHeure()).toLowerCase().contains(query));
    }
}
