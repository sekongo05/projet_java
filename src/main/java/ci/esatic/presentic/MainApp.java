package ci.esatic.presentic;

import atlantafx.base.theme.PrimerLight;
import ci.esatic.presentic.config.AppContext;
import ci.esatic.presentic.util.SceneNavigator;
import javafx.application.Application;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Classe JavaFX principale de PrésenTIC : applique le thème AtlantaFX et initialise le contexte applicatif.
 *
 * <p>TODO [LEAD] Remplacer l'écran d'accueil temporaire par LoginView dès que l'authentification est implémentée.</p>
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        AppContext appContext = new AppContext();
        SceneNavigator navigator = new SceneNavigator(primaryStage);

        String appNom = appContext.getAppConfig().getAppNom();
        Label placeholder = new Label(appNom + " — " + appContext.getAppConfig().getEcoleNom());
        placeholder.getStyleClass().add("school-title");
        StackPane root = new StackPane(placeholder);

        navigator.afficher(root, appNom + " — " + appContext.getAppConfig().getEcoleSigle(), 900, 600);
    }
}
