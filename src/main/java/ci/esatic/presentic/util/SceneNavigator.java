package ci.esatic.presentic.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Gestionnaire de navigation entre les écrans JavaFX (Java pur).
 */
public class SceneNavigator {
    private static final String STYLESHEET = "/css/style.css";

    private final Stage primaryStage;

    public SceneNavigator(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void afficher(Parent root, String titre, double width, double height) {
        Scene scene = new Scene(root, width, height);
        var cssUrl = getClass().getResource(STYLESHEET);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        primaryStage.setTitle(titre);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }
}
