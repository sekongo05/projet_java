package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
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

/**
 * Tableau de bord Administrateur (sidebar + navigation vers CRUDs et affectations).
 */
public class AdminDashboardView extends BorderPane {
    private final AppContext appContext;

    public AdminDashboardView(AppContext appContext, Runnable onDeconnexion) {
        this.appContext = appContext;

        setTop(new HeaderView(appContext.getAppConfig(), onDeconnexion));
        setLeft(creerSidebar());
        afficherSynthese();
    }

    private VBox creerSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);

        Label menuLabel = new Label("ESPACE ADMINISTRATEUR");
        menuLabel.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 11px; -fx-font-weight: bold;");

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
        btn.getStyleClass().add(Styles.FLAT);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private void afficherSynthese() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));

        Label titre = new Label("Tableau de bord Administrateur");
        titre.getStyleClass().add("school-title");

        FlowPane cards = new FlowPane(16, 16);
        cards.getChildren().addAll(
                creerCarteStat("Classes actives",
                        appContext.getClasseController().listerClasses().size()),
                creerCarteStat("Matières actives",
                        appContext.getMatiereController().listerMatieres().size()),
                creerCarteStat("Enseignants actifs",
                        appContext.getEnseignantController().listerEnseignants().size()),
                creerCarteStat("Étudiants inscrits",
                        appContext.getEtudiantController().listerEtudiants().size()),
                creerCarteStat("Affectations actives",
                        appContext.getAffectationController().listerAffectations().size())
        );

        Label info = new Label(
                "Utilisez le menu de gauche pour administrer les classes, les matières, "
                        + "les enseignants, les étudiants et les affectations."
        );
        info.setStyle("-fx-text-fill: #5C6B7A;");
        info.setWrapText(true);

        container.getChildren().addAll(titre, cards, info);
        setCenter(container);
    }

    private Node creerCarteStat(String libelle, int valeur) {
        VBox card = new VBox(6);
        card.setPrefWidth(210);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: #FFFFFF; -fx-background-radius: 8; "
                        + "-fx-border-color: #DCE3EC; -fx-border-radius: 8;"
        );

        Label lblVal = new Label(String.valueOf(valeur));
        lblVal.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1B365D;");

        Label lblTitre = new Label(libelle);
        lblTitre.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 13px;");

        card.getChildren().addAll(lblVal, lblTitre);
        return card;
    }
}
