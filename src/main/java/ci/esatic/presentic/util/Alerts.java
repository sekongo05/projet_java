package ci.esatic.presentic.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Boîtes de dialogue JavaFX standardisées (erreur, information, confirmation, fichier exporté).
 */
public final class Alerts {

    private Alerts() {
    }

    public static void erreur(String titre, String message) {
        creerAlerte(Alert.AlertType.ERROR, titre, null, message).showAndWait();
    }

    public static void info(String titre, String message) {
        info(titre, null, message);
    }

    public static void info(String titre, String entete, String message) {
        creerAlerte(Alert.AlertType.INFORMATION, titre, entete, message).showAndWait();
    }

    public static boolean confirmer(String titre, String message) {
        return confirmer(titre, null, message);
    }

    public static boolean confirmer(String titre, String entete, String message) {
        Alert alert = creerAlerte(Alert.AlertType.CONFIRMATION, titre, entete, message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static void infoFichier(String titre, String entete, String details, File fichier) {
        String contenu = details + "\n\nEmplacement :\n" + fichier.getAbsolutePath();
        Alert alert = creerAlerte(Alert.AlertType.INFORMATION, titre, entete, contenu);

        ButtonType btnOuvrirFichier = new ButtonType("Ouvrir le fichier");
        ButtonType btnOuvrirDossier = new ButtonType("Ouvrir le dossier");
        ButtonType btnFermer = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnOuvrirFichier, btnOuvrirDossier, btnFermer);

        Optional<ButtonType> choix = alert.showAndWait();
        if (choix.isPresent()) {
            if (choix.get() == btnOuvrirFichier) {
                ouvrirAvecSysteme(fichier);
            } else if (choix.get() == btnOuvrirDossier && fichier.getParentFile() != null) {
                ouvrirAvecSysteme(fichier.getParentFile());
            }
        }
    }

    private static Alert creerAlerte(Alert.AlertType type, String titre, String entete, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(entete);
        alert.setContentText(message);
        alert.setResizable(true);
        alert.getDialogPane().setMinWidth(440);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert;
    }

    private static void ouvrirAvecSysteme(File cible) {
        if (!Desktop.isDesktopSupported()) {
            erreur("Ouverture impossible", "L'ouverture automatique n'est pas prise en charge sur ce système.");
            return;
        }
        try {
            Desktop.getDesktop().open(cible);
        } catch (IOException | UnsupportedOperationException ex) {
            erreur("Ouverture impossible", "Impossible d'ouvrir : " + cible.getAbsolutePath() + "\n" + ex.getMessage());
        }
    }
}
