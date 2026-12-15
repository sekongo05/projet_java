package ci.esatic.presentic.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;

/**
 * Gestionnaire de navigation entre les écrans JavaFX (Java pur).
 */
public class SceneNavigator {
    private static final String STYLESHEET = "/css/style.css";
    private static final String APP_ICON = "/images/presentic-logo.png";

    private final Stage primaryStage;

    public SceneNavigator(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try (InputStream iconStream = getClass().getResourceAsStream(APP_ICON)) {
            if (iconStream != null) {
                primaryStage.getIcons().add(new Image(iconStream));
            }
        } catch (Exception ignored) {
            // L'icône de fenêtre reste optionnelle si la ressource est absente.
        }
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
