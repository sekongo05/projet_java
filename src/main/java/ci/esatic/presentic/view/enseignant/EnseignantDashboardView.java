package ci.esatic.presentic.view.enseignant;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.view.common.HeaderView;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Tableau de bord Enseignant (mes classes & matières, faire l'appel, historique).
 */
public class EnseignantDashboardView extends BorderPane {
    private final AppContext appContext;

    public EnseignantDashboardView(AppContext appContext, Runnable onDeconnexion) {
        this.appContext = appContext;

        setTop(new HeaderView(appContext.getAppConfig(), onDeconnexion));
        setLeft(creerSidebar());
        afficherMesCours();
    }

    private VBox creerSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);

        Label menuLabel = new Label("ESPACE ENSEIGNANT");
        menuLabel.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button btnCours = creerBoutonNav("Mes classes & matières", this::afficherMesCours);
        Button btnAppel = creerBoutonNav("Faire l'appel", this::afficherPriseAppel);
        Button btnHistorique = creerBoutonNav("Historique des appels", this::afficherHistorique);

        sidebar.getChildren().addAll(menuLabel, btnCours, btnAppel, btnHistorique);
        return sidebar;
    }

    private Button creerBoutonNav(String libelle, Runnable action) {
        Button btn = new Button(libelle);
        btn.getStyleClass().add(Styles.FLAT);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private void afficherMesCours() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));

        Label titre = new Label("Mes classes et matières attribuées");
        titre.getStyleClass().add("school-title");

        List<AffectationDto> affectations = appContext.getAppelController().listerMesAffectations();

        TableView<AffectationDto> table = new TableView<>();
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<AffectationDto, String> colClasse = new TableColumn<>("Classe");
        colClasse.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getClasseCode() + " — " + d.getValue().getClasseLibelle()
        ));

        TableColumn<AffectationDto, String> colMatiere = new TableColumn<>("Matière");
        colMatiere.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMatiereCode() + " — " + d.getValue().getMatiereLibelle()
        ));

        table.getColumns().addAll(colClasse, colMatiere);
        table.setItems(FXCollections.observableArrayList(affectations));

        Button btnDemarrerAppel = new Button("Effectuer un appel maintenant");
        btnDemarrerAppel.getStyleClass().add(Styles.ACCENT);
        btnDemarrerAppel.setOnAction(e -> afficherPriseAppel());

        container.getChildren().addAll(titre, table, btnDemarrerAppel);
        setCenter(container);
    }

    private void afficherPriseAppel() {
        setCenter(new AppelView(appContext.getAppelController(), this::afficherDetailFiche));
    }

    private void afficherHistorique() {
        setCenter(new HistoriqueView(appContext.getHistoriqueController(), this::afficherDetailFiche));
    }

    private void afficherDetailFiche(FicheAppelDto fiche) {
        setCenter(new FicheDetailView(appContext.getHistoriqueController(), fiche, this::afficherHistorique));
    }
}
