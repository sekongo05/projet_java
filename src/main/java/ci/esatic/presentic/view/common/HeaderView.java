package ci.esatic.presentic.view.common;

import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.config.AppConfig;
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
            logoView.setFitHeight(32);
            logoView.setPreserveRatio(true);
            HBox logoPill = new HBox(logoView);
            logoPill.setAlignment(Pos.CENTER);
            logoPill.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 6; -fx-padding: 4 8 4 8;");
            getChildren().add(logoPill);
        } else {
            Label badge = new Label(appConfig.getEcoleSigle());
            badge.setStyle(
                    "-fx-background-color: #C98A4B; -fx-text-fill: #FFFFFF; "
                            + "-fx-font-weight: bold; -fx-padding: 6 12 6 12; -fx-background-radius: 8;"
            );
            getChildren().add(badge);
        }

        VBox titleBox = new VBox(1);
        Label titre = new Label(appConfig.getAppNom());
        titre.getStyleClass().add("school-title");
        Label ecole = new Label(appConfig.getEcoleNom());
        ecole.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 11px;");
        titleBox.getChildren().addAll(titre, ecole);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(titleBox, spacer);

        UtilisateurDto utilisateur = Session.getUtilisateurConnecte();
        if (utilisateur != null) {
            Label nomUser = new Label(utilisateur.getNomComplet());
            nomUser.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12.5px;");
            Label roleUser = new Label(utilisateur.getRole().name());
            roleUser.setStyle("-fx-text-fill: #F3DFC1; -fx-font-size: 10.5px; -fx-font-weight: bold;");
            VBox userBox = new VBox(1, nomUser, roleUser);
            userBox.setAlignment(Pos.CENTER_RIGHT);

            HBox userPill = new HBox(userBox);
            userPill.getStyleClass().add("user-pill");
            userPill.setAlignment(Pos.CENTER);

            Button btnDeconnexion = new Button("Déconnexion");
            btnDeconnexion.getStyleClass().add("logout-btn");
            btnDeconnexion.setOnAction(e -> {
                if (onDeconnexion != null) {
                    onDeconnexion.run();
                }
            });

            getChildren().addAll(userPill, btnDeconnexion);
        }
    }
}
