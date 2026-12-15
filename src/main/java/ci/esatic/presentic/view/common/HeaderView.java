package ci.esatic.presentic.view.common;

import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.util.Images;
import ci.esatic.presentic.util.Session;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import java.io.InputStream;

/**
 * Bandeau d'en-tête commun affichant le logo, le nom paramétrable de l'école,
 * l'utilisateur connecté et le bouton de déconnexion.
 */
public class HeaderView extends HBox {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE dd/MM/yyyy", Locale.FRENCH);
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.FRENCH);

    public HeaderView(AppConfig appConfig, Runnable onDeconnexion) {
        getStyleClass().add("app-header");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(14);

        VBox titleBox = new VBox(1);
        Label titre = new Label(appConfig.getAppNom());
        titre.getStyleClass().add("school-title");
        Label ecole = new Label(appConfig.getEcoleNom());
        ecole.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 11px;");
        titleBox.getChildren().addAll(titre, ecole);

        HBox appBrand = new HBox(10);
        appBrand.setAlignment(Pos.CENTER_LEFT);
        Image appLogo = Images.chargerImage(appConfig.getAppLogo());
        if (appLogo != null) {
            ImageView appLogoView = new ImageView(appLogo);
            appLogoView.setFitHeight(34);
            appLogoView.setPreserveRatio(true);
            appLogoView.setSmooth(true);
            HBox logoFrame = new HBox(appLogoView);
            logoFrame.setAlignment(Pos.CENTER);
            logoFrame.setStyle(
                    "-fx-border-color: rgba(255, 255, 255, 0.25); "
                            + "-fx-border-width: 1; "
                            + "-fx-border-radius: 9; "
                            + "-fx-background-radius: 9;"
            );
            appBrand.getChildren().add(logoFrame);
        }
        appBrand.getChildren().add(titleBox);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        SVGPath calendarIcon = new SVGPath();
        calendarIcon.setContent("M8 2v4 M16 2v4 M3 10h18 M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z");
        calendarIcon.setFill(Color.TRANSPARENT);
        calendarIcon.setStroke(Color.web("#F3DFC1"));
        calendarIcon.setStrokeWidth(1.9);
        calendarIcon.setStrokeLineCap(StrokeLineCap.ROUND);
        calendarIcon.setStrokeLineJoin(StrokeLineJoin.ROUND);
        calendarIcon.setScaleX(0.65);
        calendarIcon.setScaleY(0.65);

        Label dateLabel = new Label();
        dateLabel.getStyleClass().add("header-clock-date");
        Label timeLabel = new Label();
        timeLabel.getStyleClass().add("header-clock-time");
        mettreAJourHorloge(dateLabel, timeLabel);

        HBox clockPill = new HBox(8, calendarIcon, dateLabel, timeLabel);
        clockPill.getStyleClass().add("header-clock-pill");
        clockPill.setAlignment(Pos.CENTER_LEFT);

        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                mettreAJourHorloge(dateLabel, timeLabel)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                clock.stop();
            } else {
                mettreAJourHorloge(dateLabel, timeLabel);
                clock.play();
            }
        });

        getChildren().addAll(appBrand, spacer, clockPill);

        UtilisateurDto utilisateur = Session.getUtilisateurConnecte();
        if (utilisateur != null) {
            Label avatarLabel = new Label(extraireInitiales(utilisateur.getNomComplet()));
            avatarLabel.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 11.5px;");
            StackPane avatar = new StackPane(avatarLabel);
            avatar.setPrefSize(28, 28);
            avatar.setMinSize(28, 28);
            avatar.setMaxSize(28, 28);
            avatar.setStyle("-fx-background-color: #C98A4B; -fx-background-radius: 14;");

            Label nomUser = new Label(utilisateur.getNomComplet());
            nomUser.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");
            String libelleRole = utilisateur.getRole() == Role.ADMINISTRATEUR ? "Administrateur" : "Enseignant";
            Label roleUser = new Label(libelleRole);
            roleUser.setStyle("-fx-text-fill: #F3DFC1; -fx-font-size: 10.5px; -fx-font-weight: 600;");
            VBox userBox = new VBox(1, nomUser, roleUser);
            userBox.setAlignment(Pos.CENTER_LEFT);

            HBox userPill = new HBox(10, avatar, userBox);
            userPill.getStyleClass().add("user-pill");
            userPill.setAlignment(Pos.CENTER_LEFT);
            userPill.setStyle("-fx-padding: 5 14 5 7;");

            SVGPath logoutIcon = new SVGPath();
            logoutIcon.setContent("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5 M21 12H9");
            logoutIcon.setFill(Color.TRANSPARENT);
            logoutIcon.setStroke(Color.WHITE);
            logoutIcon.setStrokeWidth(2.0);
            logoutIcon.setStrokeLineCap(StrokeLineCap.ROUND);
            logoutIcon.setStrokeLineJoin(StrokeLineJoin.ROUND);
            logoutIcon.setScaleX(0.85);
            logoutIcon.setScaleY(0.85);

            Button btnDeconnexion = new Button();
            btnDeconnexion.setGraphic(logoutIcon);
            btnDeconnexion.setTooltip(new Tooltip("Déconnexion"));
            btnDeconnexion.setAccessibleText("Déconnexion");
            btnDeconnexion.getStyleClass().add("logout-btn");
            btnDeconnexion.setOnAction(e -> {
                if (onDeconnexion != null) {
                    onDeconnexion.run();
                }
            });

            getChildren().addAll(userPill, btnDeconnexion);
        }
    }

    private void mettreAJourHorloge(Label dateLabel, Label timeLabel) {
        LocalDateTime maintenant = LocalDateTime.now();
        dateLabel.setText(maintenant.format(DATE_FORMATTER));
        timeLabel.setText(maintenant.format(TIME_FORMATTER));
    }

    private String extraireInitiales(String nomComplet) {
        if (nomComplet == null || nomComplet.isBlank()) {
            return "U";
        }
        String[] parts = nomComplet.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
