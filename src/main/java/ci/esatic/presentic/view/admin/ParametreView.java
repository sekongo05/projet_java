package ci.esatic.presentic.view.admin;

import atlantafx.base.theme.Styles;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.parametre.controller.ParametreController;
import ci.esatic.presentic.parametre.dto.ParametreDto;
import ci.esatic.presentic.util.Alerts;
import ci.esatic.presentic.util.Images;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Écran Administrateur de paramétrage de l'établissement et des exports.
 */
public class ParametreView extends BorderPane {
    private final ParametreController parametreController;
    private final Runnable onParametresModifies;

    private final TextField sigleField = new TextField();
    private final TextField nomField = new TextField();
    private final TextField sloganField = new TextField();
    private final TextField logoField = new TextField();
    private final TextField exportDirField = new TextField();
    private final TextField creneauxField = new TextField();
    private final ImageView logoPreview = new ImageView();
    private final Label logoPlaceholder = new Label("Aucun logo");

    public ParametreView(ParametreController parametreController, Runnable onParametresModifies) {
        this.parametreController = parametreController;
        this.onParametresModifies = onParametresModifies;

        setPadding(new Insets(24));

        VBox container = new VBox(18);
        Label titre = new Label("Paramétrage de l'établissement");
        titre.getStyleClass().add("school-title");

        Label sousTitre = new Label(
                "Personnalisez l'identité de l'établissement et le dossier d'export. "
                        + "Les modifications sont enregistrées en base et appliquées immédiatement."
        );
        sousTitre.getStyleClass().add("section-subtitle");
        sousTitre.setWrapText(true);

        VBox formCard = new VBox(16);
        formCard.getStyleClass().add("surface-card");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);

        sigleField.setPromptText("Ex. ESATIC");
        nomField.setPromptText("Ex. ESATIC — École Supérieure Africaine des TIC");
        sloganField.setPromptText("Ex. Plateforme académique");
        logoField.setPromptText("Chemin local ou ressource (/images/...) — optionnel");
        exportDirField.setPromptText("Ex. exports");
        creneauxField.setPromptText("Ex. 07h30 - 10h00, 10h15 - 12h45, 14h30 - 17h00");

        logoField.textProperty().addListener((obs, oldVal, newVal) -> mettreAJourApercuLogo(newVal));

        Button btnParcourir = new Button("Parcourir...");
        btnParcourir.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnParcourir.setOnAction(e -> choisirLogo());

        Button btnEffacerLogo = new Button("Effacer");
        btnEffacerLogo.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnEffacerLogo.setOnAction(e -> logoField.clear());

        HBox logoInputRow = new HBox(8, logoField, btnParcourir, btnEffacerLogo);
        HBox.setHgrow(logoField, Priority.ALWAYS);
        logoInputRow.setAlignment(Pos.CENTER_LEFT);

        logoPreview.setFitHeight(48);
        logoPreview.setFitWidth(140);
        logoPreview.setPreserveRatio(true);
        logoPreview.setSmooth(true);

        logoPlaceholder.getStyleClass().add("section-subtitle");
        StackPane previewBox = new StackPane(logoPlaceholder, logoPreview);
        previewBox.setMinHeight(56);
        previewBox.setAlignment(Pos.CENTER_LEFT);

        VBox logoBox = new VBox(8, logoInputRow, previewBox);

        grid.add(creerLabel("Sigle de l'école *"), 0, 0);
        grid.add(sigleField, 1, 0);
        grid.add(creerLabel("Nom complet *"), 0, 1);
        grid.add(nomField, 1, 1);
        grid.add(creerLabel("Slogan"), 0, 2);
        grid.add(sloganField, 1, 2);
        grid.add(creerLabel("Logo de l'école"), 0, 3);
        grid.add(logoBox, 1, 3);
        grid.add(creerLabel("Dossier d'export *"), 0, 4);
        grid.add(exportDirField, 1, 4);
        grid.add(creerLabel("Créneaux de cours *"), 0, 5);
        grid.add(creneauxField, 1, 5);

        GridPane.setHgrow(sigleField, Priority.ALWAYS);
        GridPane.setHgrow(nomField, Priority.ALWAYS);
        GridPane.setHgrow(sloganField, Priority.ALWAYS);
        GridPane.setHgrow(logoBox, Priority.ALWAYS);
        GridPane.setHgrow(exportDirField, Priority.ALWAYS);
        GridPane.setHgrow(creneauxField, Priority.ALWAYS);

        Button btnEnregistrer = new Button("Enregistrer les paramètres");
        btnEnregistrer.getStyleClass().add(Styles.ACCENT);
        btnEnregistrer.setOnAction(e -> enregistrer());

        Button btnReinitialiser = new Button("Réinitialiser par défaut");
        btnReinitialiser.getStyleClass().add(Styles.BUTTON_OUTLINED);
        btnReinitialiser.setOnAction(e -> reinitialiser());

        HBox actions = new HBox(12, btnEnregistrer, btnReinitialiser);
        actions.setAlignment(Pos.CENTER_LEFT);

        formCard.getChildren().addAll(grid, actions);
        container.getChildren().addAll(titre, sousTitre, formCard);
        setTop(container);

        charger();
    }

    private Label creerLabel(String texte) {
        Label label = new Label(texte);
        label.setMinWidth(145);
        label.getStyleClass().add("login-field-label");
        return label;
    }

    private void charger() {
        remplirChamps(parametreController.chargerParametres());
    }

    private void remplirChamps(ParametreDto dto) {
        sigleField.setText(dto.getEcoleSigle());
        nomField.setText(dto.getEcoleNom());
        sloganField.setText(dto.getEcoleSlogan());
        logoField.setText(dto.getEcoleLogo());
        exportDirField.setText(dto.getExportDir());
        creneauxField.setText(dto.getSeancesCreneaux());
        mettreAJourApercuLogo(dto.getEcoleLogo());
    }

    private void mettreAJourApercuLogo(String chemin) {
        Image image = Images.chargerImage(chemin);
        logoPreview.setImage(image);
        boolean visible = image != null;
        logoPreview.setVisible(visible);
        logoPlaceholder.setVisible(!visible);
    }

    private void choisirLogo() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir le logo de l'établissement");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images (PNG, JPG, JPEG)", "*.png", "*.jpg", "*.jpeg")
        );
        if (getScene() != null && getScene().getWindow() != null) {
            File fichier = chooser.showOpenDialog(getScene().getWindow());
            if (fichier != null) {
                logoField.setText(fichier.getAbsolutePath());
            }
        }
    }

    private void enregistrer() {
        try {
            ParametreDto dto = new ParametreDto(
                    sigleField.getText(),
                    nomField.getText(),
                    sloganField.getText(),
                    logoField.getText(),
                    exportDirField.getText(),
                    creneauxField.getText()
            );
            remplirChamps(parametreController.enregistrer(dto));
            if (onParametresModifies != null) {
                onParametresModifies.run();
            }
            Alerts.info("Paramètres enregistrés",
                    "Les paramètres de l'établissement ont été enregistrés et appliqués.");
        } catch (MetierException ex) {
            Alerts.erreur("Validation impossible", ex.getMessage());
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur d'enregistrement", ex.getMessage());
        }
    }

    private void reinitialiser() {
        boolean confirme = Alerts.confirmer(
                "Réinitialiser les paramètres",
                "Restaurer les valeurs par défaut ?",
                "Les paramètres enregistrés en base seront supprimés et remplacés par la configuration par défaut."
        );
        if (!confirme) {
            return;
        }
        try {
            remplirChamps(parametreController.reinitialiserParDefaut());
            if (onParametresModifies != null) {
                onParametresModifies.run();
            }
            Alerts.info("Paramètres réinitialisés",
                    "Les valeurs par défaut ont été restaurées.");
        } catch (RuntimeException ex) {
            Alerts.erreur("Erreur de réinitialisation", ex.getMessage());
        }
    }
}
