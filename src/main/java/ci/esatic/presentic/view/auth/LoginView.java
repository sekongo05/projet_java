package ci.esatic.presentic.view.auth;

import ci.esatic.presentic.auth.controller.LoginController;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.exception.MetierException;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.skin.TextFieldSkin;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.InputStream;
import java.util.function.Consumer;

/**
 * Écran JavaFX de connexion en deux volets (identité de l'école + formulaire sécurisé).
 */
public class LoginView extends StackPane {
    private final LoginController loginController;
    private final Consumer<UtilisateurDto> onLoginSuccess;

    private final TextField loginField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField visiblePasswordField = new TextField();
    private final Label errorLabel = new Label();
    private final Button btnConnexion = new Button("Se connecter");

    public LoginView(AppConfig appConfig,
                     LoginController loginController,
                     Consumer<UtilisateurDto> onLoginSuccess) {
        this.loginController = loginController;
        this.onLoginSuccess = onLoginSuccess;

        setPadding(new Insets(28));
        getStyleClass().add("login-root");

        HBox card = new HBox();
        card.getStyleClass().add("login-card");
        card.setMaxWidth(820);
        card.setMaxHeight(490);

        VBox brandPanel = buildBrandPanel(appConfig);
        VBox formPanel = buildFormPanel();
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        card.getChildren().addAll(brandPanel, formPanel);
        getChildren().add(card);

        Platform.runLater(loginField::requestFocus);
    }

    private VBox buildBrandPanel(AppConfig appConfig) {
        VBox panel = new VBox(16);
        panel.getStyleClass().add("login-brand-panel");
        panel.setPrefWidth(330);
        panel.setMinWidth(310);
        panel.setAlignment(Pos.TOP_LEFT);

        InputStream logoStream = appConfig.getEcoleLogo() == null || appConfig.getEcoleLogo().isBlank()
                ? null
                : getClass().getResourceAsStream(appConfig.getEcoleLogo());
        if (logoStream != null) {
            ImageView logoView = new ImageView(new Image(logoStream));
            logoView.setFitHeight(52);
            logoView.setPreserveRatio(true);
            StackPane logoFrame = new StackPane(logoView);
            logoFrame.getStyleClass().add("login-logo-frame");
            logoFrame.setMaxWidth(Region.USE_PREF_SIZE);
            panel.getChildren().add(logoFrame);
        }

        Label pill = new Label(appConfig.getEcoleSigle() + " • GESTION DES PRÉSENCES");
        pill.getStyleClass().add("login-brand-pill");

        Label appTitle = new Label(appConfig.getAppNom());
        appTitle.getStyleClass().add("login-brand-title");

        Label schoolSubtitle = new Label(appConfig.getEcoleNom());
        schoolSubtitle.getStyleClass().add("login-brand-subtitle");
        schoolSubtitle.setWrapText(true);

        VBox features = new VBox(10);
        features.setPadding(new Insets(12, 0, 0, 0));
        features.getChildren().addAll(
                buildFeatureRow("Appel numérique rapide par séance"),
                buildFeatureRow("Suivi des absences et justificatifs"),
                buildFeatureRow("Exports PDF et Excel instantanés")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("Plateforme académique");
        footer.getStyleClass().add("login-brand-footer");

        panel.getChildren().addAll(pill, appTitle, schoolSubtitle, features, spacer, footer);
        return panel;
    }

    private HBox buildFeatureRow(String text) {
        Region dot = new Region();
        dot.getStyleClass().add("login-feature-dot");

        Label label = new Label(text);
        label.getStyleClass().add("login-feature-text");
        label.setWrapText(true);

        HBox row = new HBox(10, dot, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox buildFormPanel() {
        VBox panel = new VBox(14);
        panel.getStyleClass().add("login-form-panel");
        panel.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label("Connexion");
        heading.getStyleClass().add("login-heading");

        Label subheading = new Label("Accédez à votre espace administrateur ou enseignant");
        subheading.getStyleClass().add("login-subheading");
        subheading.setWrapText(true);

        VBox headerBox = new VBox(4, heading, subheading);
        headerBox.setPadding(new Insets(0, 0, 8, 0));

        Label lblLogin = new Label("Identifiant");
        lblLogin.getStyleClass().add("login-field-label");
        loginField.setPromptText("Ex. admin ou kouassi");
        loginField.getStyleClass().add("login-input");
        loginField.setPrefHeight(40);
        loginField.textProperty().addListener((obs, oldVal, newVal) -> masquerErreur());

        Label lblPassword = new Label("Mot de passe");
        lblPassword.getStyleClass().add("login-field-label");
        HBox passwordBox = buildPasswordBox();

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        btnConnexion.getStyleClass().add("login-submit-btn");
        btnConnexion.setPrefHeight(42);
        btnConnexion.setMaxWidth(Double.MAX_VALUE);
        btnConnexion.setDefaultButton(true);
        btnConnexion.setOnAction(e -> tenterConnexion());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label hint = new Label("Accès réservé aux administrateurs et enseignants autorisés");
        hint.getStyleClass().add("login-hint");

        VBox loginGroup = new VBox(6, lblLogin, loginField);
        VBox passwordGroup = new VBox(6, lblPassword, passwordBox);

        panel.getChildren().addAll(
                headerBox,
                loginGroup,
                passwordGroup,
                errorLabel,
                btnConnexion,
                spacer,
                hint
        );
        return panel;
    }

    private HBox buildPasswordBox() {
        passwordField.setPromptText("Saisissez votre mot de passe");
        passwordField.getStyleClass().add("login-password-inner");
        passwordField.setPrefHeight(40);
        passwordField.setSkin(new TextFieldSkin(passwordField) {
            @Override
            protected String maskText(String txt) {
                return "•".repeat(txt.length());
            }
        });

        visiblePasswordField.setPromptText("Saisissez votre mot de passe");
        visiblePasswordField.getStyleClass().add("login-password-inner");
        visiblePasswordField.setPrefHeight(40);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        passwordField.textProperty().addListener((obs, oldVal, newVal) -> masquerErreur());

        StackPane inputStack = new StackPane(passwordField, visiblePasswordField);
        HBox.setHgrow(inputStack, Priority.ALWAYS);

        Button toggleBtn = new Button("Afficher");
        toggleBtn.getStyleClass().add("login-toggle-btn");
        toggleBtn.setFocusTraversable(false);
        toggleBtn.setOnAction(e -> {
            boolean montrer = !visiblePasswordField.isVisible();
            visiblePasswordField.setVisible(montrer);
            visiblePasswordField.setManaged(montrer);
            passwordField.setVisible(!montrer);
            passwordField.setManaged(!montrer);
            toggleBtn.setText(montrer ? "Masquer" : "Afficher");
            if (montrer) {
                visiblePasswordField.requestFocus();
                visiblePasswordField.positionCaret(visiblePasswordField.getText().length());
            } else {
                passwordField.requestFocus();
                passwordField.positionCaret(passwordField.getText().length());
            }
        });

        HBox box = new HBox(4, inputStack, toggleBtn);
        box.getStyleClass().add("login-password-box");
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPrefHeight(40);

        Runnable syncFocus = () -> {
            boolean focused = passwordField.isFocused() || visiblePasswordField.isFocused();
            if (focused) {
                if (!box.getStyleClass().contains("login-password-box-focused")) {
                    box.getStyleClass().add("login-password-box-focused");
                }
            } else {
                box.getStyleClass().remove("login-password-box-focused");
            }
        };
        passwordField.focusedProperty().addListener((obs, oldVal, newVal) -> syncFocus.run());
        visiblePasswordField.focusedProperty().addListener((obs, oldVal, newVal) -> syncFocus.run());

        return box;
    }

    private void tenterConnexion() {
        masquerErreur();
        String login = loginField.getText() == null ? "" : loginField.getText().trim();
        String motDePasse = passwordField.getText() == null ? "" : passwordField.getText();

        if (login.isEmpty()) {
            afficherErreur("Veuillez saisir votre identifiant.");
            loginField.requestFocus();
            return;
        }
        if (motDePasse.isEmpty()) {
            afficherErreur("Veuillez saisir votre mot de passe.");
            if (visiblePasswordField.isVisible()) {
                visiblePasswordField.requestFocus();
            } else {
                passwordField.requestFocus();
            }
            return;
        }

        btnConnexion.setDisable(true);
        try {
            UtilisateurDto utilisateur = loginController.connecter(login, motDePasse);
            onLoginSuccess.accept(utilisateur);
        } catch (MetierException ex) {
            afficherErreur(ex.getMessage());
        } catch (RuntimeException ex) {
            afficherErreur("Impossible de contacter la base de données : " + ex.getMessage());
        } finally {
            btnConnexion.setDisable(false);
        }
    }

    private void afficherErreur(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void masquerErreur() {
        if (errorLabel.isVisible()) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }
}
