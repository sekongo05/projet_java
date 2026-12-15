package ci.esatic.presentic.util;

import javafx.scene.image.Image;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

/**
 * Utilitaire de chargement d'images depuis le classpath (/images/...) ou un fichier local.
 */
public final class Images {

    private Images() {
    }

    public static Image chargerImage(String chemin) {
        if (chemin == null || chemin.isBlank()) {
            return null;
        }
        File fichier = new File(chemin);
        if (fichier.isFile()) {
            try (InputStream stream = new FileInputStream(fichier)) {
                return new Image(stream);
            } catch (IOException e) {
                return null;
            }
        }
        try (InputStream stream = Images.class.getResourceAsStream(chemin)) {
            return stream != null ? new Image(stream) : null;
        } catch (IOException e) {
            return null;
        }
    }

    public static byte[] chargerOctets(String chemin) throws IOException {
        if (chemin == null || chemin.isBlank()) {
            return null;
        }
        File fichier = new File(chemin);
        if (fichier.isFile()) {
            return Files.readAllBytes(fichier.toPath());
        }
        try (InputStream stream = Images.class.getResourceAsStream(chemin)) {
            return stream != null ? stream.readAllBytes() : null;
        }
    }
}
