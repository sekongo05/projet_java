package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.appel.dto.FicheAppelResumeDto;
import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.view.common.HeaderView;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tableau de bord Administrateur (sidebar avec état actif + navigation vers CRUDs et affectations).
 */
public class AdminDashboardView extends BorderPane {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppContext appContext;
    private final Runnable onDeconnexion;
    private final List<Button> navButtons = new ArrayList<>();
    private Button activeButton;
    private Button btnClasses;
    private Button btnMatieres;
    private Button btnEnseignants;
    private Button btnEtudiants;
    private Button btnAffectations;

    public AdminDashboardView(AppContext appContext, Runnable onDeconnexion) {
        this.appContext = appContext;
        this.onDeconnexion = onDeconnexion;

        rafraichirHeader();
        setLeft(creerSidebar());
        if (!navButtons.isEmpty()) {
            activerBouton(navButtons.get(0));
        }
        afficherSynthese();
    }

    private void rafraichirHeader() {
        setTop(new HeaderView(appContext.getAppConfig(), onDeconnexion));
    }

    private VBox creerSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(235);

        Label menuLabel = new Label("ADMINISTRATION");
        menuLabel.getStyleClass().add("sidebar-section-label");

        Button btnSynthese = creerBoutonNav("Vue d'ensemble", this::afficherSynthese);
        btnClasses = creerBoutonNav("Classes",
                () -> setCenter(new ClasseView(appContext.getClasseController())));
        btnMatieres = creerBoutonNav("Matières",
                () -> setCenter(new MatiereView(appContext.getMatiereController())));
        btnEnseignants = creerBoutonNav("Enseignants",
                () -> setCenter(new EnseignantView(appContext.getEnseignantController())));
        btnEtudiants = creerBoutonNav("Étudiants",
                () -> setCenter(new EtudiantView(appContext.getEtudiantController())));
        btnAffectations = creerBoutonNav("Affectations",
                () -> setCenter(new AffectationView(appContext.getAffectationController())));
        Button btnParametrage = creerBoutonNav("Paramétrage",
                () -> setCenter(new ParametreView(appContext.getParametreController(), this::rafraichirHeader)));

        sidebar.getChildren().addAll(
                menuLabel,
                btnSynthese,
                btnClasses,
                btnMatieres,
                btnEnseignants,
                btnEtudiants,
                btnAffectations,
                btnParametrage
        );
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

    private void afficherSynthese() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));

        List<FicheAppelResumeDto> fiches = appContext.getHistoriqueController().listerHistorique();
        int totalPresents = fiches.stream().mapToInt(FicheAppelResumeDto::getNombrePresents).sum();
        int totalAbsents = fiches.stream().mapToInt(FicheAppelResumeDto::getNombreAbsents).sum();
        int totalLignes = totalPresents + totalAbsents;
        String tauxPresence = totalLignes == 0
                ? "—"
                : String.format("%.1f %%", (totalPresents * 100.0) / totalLignes);

        HBox banner = new HBox(16);
        banner.getStyleClass().add("welcome-banner");
        banner.setAlignment(Pos.CENTER_LEFT);

        VBox bannerText = new VBox(6);
        Label titre = new Label("Tableau de bord Administrateur");
        titre.getStyleClass().add("school-title");
        Label info = new Label(
                "Pilotez les classes, les matières, les enseignants, les étudiants et "
                        + "les affectations de cours. Cliquez sur une carte pour y accéder."
        );
        info.getStyleClass().add("section-subtitle");
        info.setWrapText(true);
        bannerText.getChildren().addAll(titre, info);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnActualiser = new Button("Actualiser");
        btnActualiser.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnActualiser.setOnAction(e -> afficherSynthese());

        banner.getChildren().addAll(bannerText, spacer, btnActualiser);

        FlowPane cards = new FlowPane(16, 16);
        cards.getChildren().addAll(
                creerCarteStat("Classes actives",
                        String.valueOf(appContext.getClasseController().listerClasses().size()), "#162D4E",
                        btnClasses::fire),
                creerCarteStat("Matières actives",
                        String.valueOf(appContext.getMatiereController().listerMatieres().size()), "#C98A4B",
                        btnMatieres::fire),
                creerCarteStat("Enseignants actifs",
                        String.valueOf(appContext.getEnseignantController().listerEnseignants().size()), "#2563EB",
                        btnEnseignants::fire),
                creerCarteStat("Étudiants inscrits",
                        String.valueOf(appContext.getEtudiantController().listerEtudiants().size()), "#0F766E",
                        btnEtudiants::fire),
                creerCarteStat("Affectations actives",
                        String.valueOf(appContext.getAffectationController().listerAffectations().size()), "#7C3AED",
                        btnAffectations::fire),
                creerCarteStat("Fiches d'appel",
                        String.valueOf(fiches.size()), "#0284C7", null),
                creerCarteStat("Taux de présence",
                        tauxPresence, "#16A34A", null)
        );

        HBox detailsRow = new HBox(16);
        VBox.setVgrow(detailsRow, Priority.ALWAYS);

        VBox recentCard = creerCarteDerniersAppels(fiches);
        HBox.setHgrow(recentCard, Priority.ALWAYS);

        VBox chartCard = creerCarteRepartition(totalPresents, totalAbsents);
        detailsRow.getChildren().addAll(recentCard, chartCard);

        container.getChildren().addAll(banner, cards, detailsRow);
        setCenter(container);
    }

    private VBox creerCarteDerniersAppels(List<FicheAppelResumeDto> fiches) {
        VBox card = new VBox(10);
        card.getStyleClass().add("surface-card");

        Label titre = new Label("Derniers appels enregistrés");
        titre.getStyleClass().add("section-heading");

        TableView<FicheAppelResumeDto> table = new TableView<>();
        table.getStyleClass().addAll(Styles.STRIPED, Styles.BORDERED);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucun appel enregistré pour le moment."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<FicheAppelResumeDto, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateHeure() != null ? d.getValue().getDateHeure().format(DATE_FORMATTER) : ""
        ));

        TableColumn<FicheAppelResumeDto, String> colCreneau = new TableColumn<>("Séance");
        colCreneau.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCreneauHoraire() == null ? "—" : d.getValue().getCreneauHoraire()
        ));

        TableColumn<FicheAppelResumeDto, String> colClasse = new TableColumn<>("Classe");
        colClasse.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClasseLibelle()));

        TableColumn<FicheAppelResumeDto, String> colMatiere = new TableColumn<>("Matière");
        colMatiere.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMatiereLibelle()));

        TableColumn<FicheAppelResumeDto, String> colEnseignant = new TableColumn<>("Enseignant");
        colEnseignant.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEnseignantNomComplet()));

        TableColumn<FicheAppelResumeDto, String> colStats = new TableColumn<>("Présents / Absents");
        colStats.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getNombrePresents() + " P / " + d.getValue().getNombreAbsents() + " A"
        ));

        table.getColumns().addAll(colDate, colCreneau, colClasse, colMatiere, colEnseignant, colStats);
        table.setItems(FXCollections.observableArrayList(fiches.stream().limit(8).toList()));

        card.getChildren().addAll(titre, table);
        return card;
    }

    private VBox creerCarteRepartition(int totalPresents, int totalAbsents) {
        VBox card = new VBox(10);
        card.getStyleClass().add("surface-card");
        card.setPrefWidth(320);
        card.setMinWidth(290);

        Label titre = new Label("Répartition des présences");
        titre.getStyleClass().add("section-heading");
        card.getChildren().add(titre);

        if (totalPresents + totalAbsents == 0) {
            Label vide = new Label("Aucune donnée de présence disponible.");
            vide.getStyleClass().add("section-subtitle");
            card.getChildren().add(vide);
            return card;
        }

        PieChart chart = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data("Présents (" + totalPresents + ")", totalPresents),
                new PieChart.Data("Absents (" + totalAbsents + ")", totalAbsents)
        ));
        chart.setLabelsVisible(false);
        chart.setLegendVisible(true);
        chart.setPrefHeight(240);
        VBox.setVgrow(chart, Priority.ALWAYS);

        card.getChildren().add(chart);
        return card;
    }

    private Node creerCarteStat(String libelle, String valeur, String accentColor, Runnable onClick) {
        VBox card = new VBox(6);
        card.setPrefWidth(205);
        card.getStyleClass().add("stat-card");
        card.setStyle("-fx-border-color: " + accentColor + " #E2E8F0 #E2E8F0 #E2E8F0; -fx-border-width: 3 1 1 1;");
        if (onClick != null) {
            card.getStyleClass().add("stat-card-clickable");
            card.setOnMouseClicked(e -> onClick.run());
        }

        Label lblVal = new Label(valeur);
        lblVal.getStyleClass().add("stat-value");

        Label lblTitre = new Label(libelle);
        lblTitre.getStyleClass().add("stat-label");

        card.getChildren().addAll(lblVal, lblTitre);
        return card;
    }
}
