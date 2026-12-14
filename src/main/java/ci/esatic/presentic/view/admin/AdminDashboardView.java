package ci.esatic.presentic.view.admin;

import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.view.common.HeaderView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Tableau de bord Administrateur (sidebar avec état actif + navigation vers CRUDs et affectations).
 */
public class AdminDashboardView extends BorderPane {
    private final AppContext appContext;
    private final List<Button> navButtons = new ArrayList<>();
    private Button activeButton;

    public AdminDashboardView(AppContext appContext, Runnable onDeconnexion) {
        this.appContext = appContext;

        setTop(new HeaderView(appContext.getAppConfig(), onDeconnexion));
        setLeft(creerSidebar());
        if (!navButtons.isEmpty()) {
            activerBouton(navButtons.get(0));
        }
        afficherSynthese();
    }

    private VBox creerSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(235);

        Label menuLabel = new Label("ADMINISTRATION");
        menuLabel.getStyleClass().add("sidebar-section-label");

        Button btnSynthese = creerBoutonNav("Vue d'ensemble", this::afficherSynthese);
        Button btnClasses = creerBoutonNav("Classes",
                () -> setCenter(new ClasseView(appContext.getClasseController())));
        Button btnMatieres = creerBoutonNav("Matières",
                () -> setCenter(new MatiereView(appContext.getMatiereController())));
        Button btnEnseignants = creerBoutonNav("Enseignants",
                () -> setCenter(new EnseignantView(appContext.getEnseignantController())));
        Button btnEtudiants = creerBoutonNav("Étudiants",
                () -> setCenter(new EtudiantView(appContext.getEtudiantController())));
        Button btnAffectations = creerBoutonNav("Affectations",
                () -> setCenter(new AffectationView(appContext.getAffectationController())));

        sidebar.getChildren().addAll(
                menuLabel,
                btnSynthese,
                btnClasses,
                btnMatieres,
                btnEnseignants,
                btnEtudiants,
                btnAffectations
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

        VBox banner = new VBox(6);
        banner.getStyleClass().add("welcome-banner");
        Label titre = new Label("Tableau de bord Administrateur");
        titre.getStyleClass().add("school-title");
        Label info = new Label(
                "Pilotez les classes, les matières, les enseignants, les étudiants et "
                        + "les affectations de cours depuis le menu latéral."
        );
        info.getStyleClass().add("section-subtitle");
        info.setWrapText(true);
        banner.getChildren().addAll(titre, info);

        FlowPane cards = new FlowPane(16, 16);
        cards.getChildren().addAll(
                creerCarteStat("Classes actives",
                        appContext.getClasseController().listerClasses().size(), "#162D4E"),
                creerCarteStat("Matières actives",
                        appContext.getMatiereController().listerMatieres().size(), "#C98A4B"),
                creerCarteStat("Enseignants actifs",
                        appContext.getEnseignantController().listerEnseignants().size(), "#2563EB"),
                creerCarteStat("Étudiants inscrits",
                        appContext.getEtudiantController().listerEtudiants().size(), "#0F766E"),
                creerCarteStat("Affectations actives",
                        appContext.getAffectationController().listerAffectations().size(), "#7C3AED")
        );

        container.getChildren().addAll(banner, cards);
        setCenter(container);
    }

    private Node creerCarteStat(String libelle, int valeur, String accentColor) {
        VBox card = new VBox(6);
        card.setPrefWidth(215);
        card.getStyleClass().add("stat-card");
        card.setStyle("-fx-border-color: " + accentColor + " #E2E8F0 #E2E8F0 #E2E8F0; -fx-border-width: 3 1 1 1;");

        Label lblVal = new Label(String.valueOf(valeur));
        lblVal.getStyleClass().add("stat-value");

        Label lblTitre = new Label(libelle);
        lblTitre.getStyleClass().add("stat-label");

        card.getChildren().addAll(lblVal, lblTitre);
        return card;
    }
}
