package ci.esatic.presentic.view.common;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.util.Session;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.InputStream;

/**
 * Bandeau d'en-tête commun affichant le logo, le nom paramétrable de l'école,
 * l'utilisateur connecté et le bouton de déconnexion.
 */
public class HeaderView extends HBox {

    public HeaderView(AppConfig appConfig, Runnable onDeconnexion) {
        getStyleClass().add("app-header");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(14);

        String logoPath = appConfig.getEcoleLogo();
        InputStream logoStream = logoPath == null || logoPath.isBlank()
                ? null
                : getClass().getResourceAsStream(logoPath);

        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitHeight(36);
            logoView.setPreserveRatio(true);
            getChildren().add(logoView);
        } else {
            Label badge = new Label(appConfig.getEcoleSigle());
            badge.setStyle(
                    "-fx-background-color: #C98A4B; -fx-text-fill: #FFFFFF; "
                            + "-fx-font-weight: bold; -fx-padding: 6 12 6 12; -fx-background-radius: 6;"
            );
            getChildren().add(badge);
        }

        Label titre = new Label(appConfig.getAppNom() + " — " + appConfig.getEcoleNom());
        titre.getStyleClass().add("school-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(titre, spacer);

        UtilisateurDto utilisateur = Session.getUtilisateurConnecte();
        if (utilisateur != null) {
            Label nomUser = new Label(utilisateur.getNomComplet());
            nomUser.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");
            Label roleUser = new Label(utilisateur.getRole().name());
            roleUser.setStyle("-fx-text-fill: #D5E0EE; -fx-font-size: 11px;");
            VBox userBox = new VBox(2, nomUser, roleUser);
            userBox.setAlignment(Pos.CENTER_RIGHT);

            Button btnDeconnexion = new Button("Se déconnecter");
            btnDeconnexion.getStyleClass().addAll(Styles.BUTTON_OUTLINED);
            btnDeconnexion.setStyle("-fx-text-fill: #FFFFFF; -fx-border-color: #D5E0EE;");
            btnDeconnexion.setOnAction(e -> {
                if (onDeconnexion != null) {
                    onDeconnexion.run();
                }
            });

            getChildren().addAll(userBox, btnDeconnexion);
        }
    }
}
