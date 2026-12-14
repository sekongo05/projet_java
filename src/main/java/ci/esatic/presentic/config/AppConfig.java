package ci.esatic.presentic.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuration centralisée chargée depuis application.properties
 * avec surcharge possible par variables d'environnement.
 */
public class AppConfig {
    private static final String DEFAULT_PROPERTIES = "/application.properties";

    private final Properties properties = new Properties();

    public AppConfig() {
        this(DEFAULT_PROPERTIES);
    }

    public AppConfig(String resourcePath) {
        try (InputStream stream = getClass().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Fichier de configuration introuvable : " + resourcePath);
            }
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger " + resourcePath, e);
        }
    }

    public String getAppNom() {
        return getEnvOrProperty("APP_NOM", "app.nom");
    }

    public String getDbUrl() {
        return getEnvOrProperty("DB_URL", "db.url");
    }

    public String getDbUser() {
        return getEnvOrProperty("DB_USER", "db.user");
    }

    public String getDbPassword() {
        return getEnvOrProperty("DB_PASSWORD", "db.password");
    }

    public String getEcoleSigle() {
        return getEnvOrProperty("APP_ECOLE_SIGLE", "app.ecole.sigle");
    }

    public String getEcoleNom() {
        return getEnvOrProperty("APP_ECOLE_NOM", "app.ecole.nom");
    }

    public String getEcoleLogo() {
        return getEnvOrProperty("APP_ECOLE_LOGO", "app.ecole.logo");
    }

    public String getExportDir() {
        return getEnvOrProperty("APP_EXPORT_DIR", "app.export.dir");
    }

    private String getEnvOrProperty(String envKey, String propertyKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return properties.getProperty(propertyKey, "");
    }
}
