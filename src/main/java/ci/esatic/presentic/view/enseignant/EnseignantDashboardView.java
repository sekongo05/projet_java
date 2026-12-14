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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Tableau de bord Enseignant (mes classes & matières, faire l'appel, historique).
 */
public class EnseignantDashboardView extends BorderPane {
    private final AppContext appContext;
    private final List<Button> navButtons = new ArrayList<>();
    private Button activeButton;

    public EnseignantDashboardView(AppContext appContext, Runnable onDeconnexion) {
        this.appContext = appContext;

        setTop(new HeaderView(appContext.getAppConfig(), onDeconnexion));
        setLeft(creerSidebar());
        if (!navButtons.isEmpty()) {
            activerBouton(navButtons.get(0));
        }
        afficherMesCours();
    }

    private VBox creerSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(235);

        Label menuLabel = new Label("ESPACE ENSEIGNANT");
        menuLabel.getStyleClass().add("sidebar-section-label");

        Button btnCours = creerBoutonNav("Mes classes & matières", this::afficherMesCours);
        Button btnAppel = creerBoutonNav("Faire l'appel", this::afficherPriseAppel);
        Button btnHistorique = creerBoutonNav("Historique des appels", this::afficherHistorique);

        sidebar.getChildren().addAll(menuLabel, btnCours, btnAppel, btnHistorique);
        return sidebar;
    }

    private Button creerBoutonNav(String libelle, Runnable action) {
        Button btn = new Button(libelle);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> {
            activerBouton(btn);
            action.run();
        });
        navButtons.add(btn);
        return btn;
    }

    private void activerBouton(Button bouton) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-btn-active");
        }
        activeButton = bouton;
        if (!activeButton.getStyleClass().contains("nav-btn-active")) {
            activeButton.getStyleClass().add("nav-btn-active");
        }
    }

    private void afficherMesCours() {
        VBox container = new VBox(18);
        container.setPadding(new Insets(24));

        List<AffectationDto> affectations = appContext.getAppelController().listerMesAffectations();
        int nbFiches = appContext.getHistoriqueController().listerHistorique().size();

        HBox banner = new HBox(16);
        banner.getStyleClass().add("welcome-banner");
        banner.setAlignment(Pos.CENTER_LEFT);

        VBox textBox = new VBox(4);
        Label titre = new Label("Mes classes et matières attribuées");
        titre.getStyleClass().add("school-title");
        Label sousTitre = new Label(
                affectations.size() + " cours attribué(s)  •  "
                        + nbFiches + " fiche(s) d'appel enregistrée(s)"
        );
        sousTitre.getStyleClass().add("section-subtitle");
        textBox.getChildren().addAll(titre, sousTitre);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnDemarrerAppel = new Button("Effectuer un appel maintenant");
        btnDemarrerAppel.getStyleClass().add(Styles.ACCENT);
        btnDemarrerAppel.setOnAction(e -> {
            if (navButtons.size() > 1) {
                activerBouton(navButtons.get(1));
            }
            afficherPriseAppel();
        });

        banner.getChildren().addAll(textBox, spacer, btnDemarrerAppel);

        VBox tableCard = new VBox(10);
        tableCard.getStyleClass().add("surface-card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        TableView<AffectationDto> table = new TableView<>();
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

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
        tableCard.getChildren().add(table);

        container.getChildren().addAll(banner, tableCard);
        setCenter(container);
    }

    private void afficherPriseAppel() {
        setCenter(new AppelView(appContext.getAppelController(), this::afficherDetailFiche));
    }

    private void afficherHistorique() {
        setCenter(new HistoriqueView(appContext.getHistoriqueController(), this::afficherDetailFiche));
    }

    private void afficherDetailFiche(FicheAppelDto fiche) {
        if (navButtons.size() > 2) {
            activerBouton(navButtons.get(2));
        }
        setCenter(new FicheDetailView(appContext.getHistoriqueController(), fiche, this::afficherHistorique));
    }
}
