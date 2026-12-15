package ci.esatic.presentic;

import atlantafx.base.theme.PrimerLight;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.util.Alerts;
import ci.esatic.presentic.util.SceneNavigator;
import ci.esatic.presentic.view.admin.AdminDashboardView;
import ci.esatic.presentic.view.auth.LoginView;
import ci.esatic.presentic.view.enseignant.EnseignantDashboardView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe JavaFX principale de PrésenTIC : applique le thème AtlantaFX, initialise PostgreSQL
 * et orchestre la navigation entre LoginView et les tableaux de bord Administrateur / Enseignant.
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
            appContext.getParametreService().chargerEtAppliquerDepuisBase();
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
        EnseignantDashboardView enseignantView = new EnseignantDashboardView(appContext, this::deconnecter);
        navigator.afficher(
                enseignantView,
                appContext.getAppConfig().getAppNom() + " — Espace Enseignant",
                1150,
                740
        );
    }

    private void deconnecter() {
        appContext.getLoginController().deconnecter();
        afficherConnexion();
    }
}
