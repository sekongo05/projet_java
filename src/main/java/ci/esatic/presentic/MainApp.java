package ci.esatic.presentic;

import atlantafx.base.theme.PrimerLight;
import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.util.Alerts;
import ci.esatic.presentic.util.SceneNavigator;
import ci.esatic.presentic.view.admin.AdminDashboardView;
import ci.esatic.presentic.view.auth.LoginView;
import ci.esatic.presentic.view.common.HeaderView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Classe JavaFX principale de PrésenTIC : applique le thème AtlantaFX, initialise PostgreSQL
 * et orchestre la navigation entre LoginView et les tableaux de bord.
 */
public class MainApp extends Application {
    private AppContext appContext;
    private SceneNavigator navigator;

    @Override
    public void start(Stage primaryStage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        this.appContext = new AppContext();
        this.navigator = new SceneNavigator(primaryStage);

        try {
            appContext.getDatabase().initialiserSchema();
            appContext.getDataInitializer().initialiserSiVide();
        } catch (RuntimeException ex) {
            Alerts.erreur(
                    "Base de données inaccessible",
                    "Vérifiez que PostgreSQL est démarré (docker compose up -d).\n\n" + ex.getMessage()
            );
        }

        afficherConnexion();
    }

    private void afficherConnexion() {
        String titre = appContext.getAppConfig().getAppNom() + " — Connexion";
        LoginView loginView = new LoginView(
                appContext.getAppConfig(),
                appContext.getLoginController(),
                this::orienterApresConnexion
        );
        navigator.afficher(loginView, titre, 920, 620);
    }

    private void orienterApresConnexion(UtilisateurDto utilisateur) {
        if (utilisateur.getRole() == Role.ADMINISTRATEUR) {
            AdminDashboardView adminView = new AdminDashboardView(appContext, this::deconnecter);
            navigator.afficher(
                    adminView,
                    appContext.getAppConfig().getAppNom() + " — Administration",
                    1200,
                    760
            );
            return;
        }
        afficherEspaceEnseignantProvisoire(utilisateur);
    }

    private void afficherEspaceEnseignantProvisoire(UtilisateurDto utilisateur) {
        BorderPane root = new BorderPane();
        root.setTop(new HeaderView(appContext.getAppConfig(), this::deconnecter));

        VBox content = new VBox(12);
        content.setPadding(new Insets(24));

        Label titre = new Label("Bienvenue, " + utilisateur.getNomComplet());
        titre.getStyleClass().add("school-title");

        Label info = new Label(
                "Espace Enseignant (en attente de l'intégration de EnseignantDashboardView "
                        + "sur la branche feat/enseignant-export). Vos affectations actives :"
        );
        info.setWrapText(true);

        content.getChildren().addAll(titre, info);

        List<AffectationDto> affectations = appContext.getAffectationService()
                .listerParEnseignant(utilisateur.getId());
        for (AffectationDto aff : affectations) {
            Label item = new Label("• " + aff.getClasseCode() + " — " + aff.getMatiereLibelle());
            content.getChildren().add(item);
        }

        root.setCenter(content);
        navigator.afficher(
                root,
                appContext.getAppConfig().getAppNom() + " — Espace Enseignant",
                1100,
                700
        );
    }

    private void deconnecter() {
        appContext.getLoginController().deconnecter();
        afficherConnexion();
    }
}
