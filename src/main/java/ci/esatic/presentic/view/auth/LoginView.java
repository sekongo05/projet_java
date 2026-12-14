package ci.esatic.presentic.view.auth;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.auth.controller.LoginController;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.exception.MetierException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.InputStream;
import java.util.function.Consumer;

/**
 * Écran JavaFX de connexion (Java pur + AtlantaFX + identité paramétrable de l'école).
 */
public class LoginView extends StackPane {
    private final LoginController loginController;
    private final Consumer<UtilisateurDto> onLoginSuccess;

    private final TextField loginField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    public LoginView(AppConfig appConfig,
                     LoginController loginController,
                     Consumer<UtilisateurDto> onLoginSuccess) {
        this.loginController = loginController;
        this.onLoginSuccess = onLoginSuccess;

        setPadding(new Insets(32));
        setStyle("-fx-background-color: #EEF2F7;");

        VBox card = new VBox(16);
        card.getStyleClass().add("login-container");
        card.setMaxWidth(420);
        card.setMaxHeight(460);
        card.setAlignment(Pos.CENTER);

        InputStream logoStream = appConfig.getEcoleLogo() == null || appConfig.getEcoleLogo().isBlank()
                ? null
                : getClass().getResourceAsStream(appConfig.getEcoleLogo());
        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitHeight(56);
            logoView.setPreserveRatio(true);
            card.getChildren().add(logoView);
        }

        Label appTitle = new Label(appConfig.getAppNom());
        appTitle.getStyleClass().add("school-title");
        appTitle.setStyle("-fx-font-size: 24px;");

        Label schoolSubtitle = new Label(appConfig.getEcoleNom());
        schoolSubtitle.setStyle("-fx-text-fill: #5C6B7A; -fx-font-size: 13px;");
        schoolSubtitle.setWrapText(true);

        VBox formBox = new VBox(10);
        formBox.setAlignment(Pos.CENTER_LEFT);

        Label lblLogin = new Label("Identifiant");
        loginField.setPromptText("Ex. admin ou kouassi");

        Label lblPassword = new Label("Mot de passe");
        passwordField.setPromptText("Saisissez votre mot de passe");

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button btnConnexion = new Button("Se connecter");
        btnConnexion.getStyleClass().addAll(Styles.ACCENT);
        btnConnexion.setMaxWidth(Double.MAX_VALUE);
        btnConnexion.setDefaultButton(true);
        btnConnexion.setOnAction(e -> tenterConnexion());

        formBox.getChildren().addAll(lblLogin, loginField, lblPassword, passwordField, errorLabel, btnConnexion);

        Label hint = new Label("Gestion des présences — Authentification requise");
        hint.setStyle("-fx-text-fill: #8A96A3; -fx-font-size: 11px;");

        card.getChildren().addAll(appTitle, schoolSubtitle, formBox, hint);
        getChildren().add(card);
    }

    private void tenterConnexion() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        try {
            UtilisateurDto utilisateur = loginController.connecter(
                    loginField.getText(),
                    passwordField.getText()
            );
            onLoginSuccess.accept(utilisateur);
        } catch (MetierException ex) {
            errorLabel.setText(ex.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } catch (RuntimeException ex) {
            errorLabel.setText("Impossible de contacter la base de données : " + ex.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }
}
