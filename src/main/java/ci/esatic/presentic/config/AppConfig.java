package ci.esatic.presentic.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration centralisée chargée depuis application.properties
 * avec surcharge possible par variables d'environnement.
 */
public class AppConfig {
    private static final String DEFAULT_PROPERTIES = "/application.properties";

    private final Properties properties = new Properties();
    private final Map<String, String> overrides = new ConcurrentHashMap<>();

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
        return getConfigurable("APP_ECOLE_SIGLE", "app.ecole.sigle");
    }

    public String getEcoleNom() {
        return getConfigurable("APP_ECOLE_NOM", "app.ecole.nom");
    }

    public String getEcoleSlogan() {
        return getConfigurable("APP_ECOLE_SLOGAN", "app.ecole.slogan");
    }

    public String getAppLogo() {
        return getEnvOrProperty("APP_LOGO", "app.logo");
    }

    public String getEcoleLogo() {
        return getConfigurable("APP_ECOLE_LOGO", "app.ecole.logo");
    }

    public String getExportDir() {
        return getConfigurable("APP_EXPORT_DIR", "app.export.dir");
    }

    public String getSeancesCreneaux() {
        return getConfigurable("APP_SEANCES_CRENEAUX", "app.seances.creneaux");
    }

    public List<String> getListeCreneaux() {
        String brut = getSeancesCreneaux();
        if (brut == null || brut.isBlank()) {
            return List.of();
        }
        return Arrays.stream(brut.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public void appliquerSurcharges(Map<String, String> nouvellesValeurs) {
        if (nouvellesValeurs == null) {
            return;
        }
        overrides.putAll(nouvellesValeurs);
    }

    public void reinitialiserSurcharges() {
        overrides.clear();
    }

    public String getValeurParDefaut(String propertyKey) {
        return properties.getProperty(propertyKey, "");
    }

    private String getConfigurable(String envKey, String propertyKey) {
        if (overrides.containsKey(propertyKey)) {
            return overrides.get(propertyKey);
        }
        return getEnvOrProperty(envKey, propertyKey);
    }

    private String getEnvOrProperty(String envKey, String propertyKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return properties.getProperty(propertyKey, "");
    }
}
