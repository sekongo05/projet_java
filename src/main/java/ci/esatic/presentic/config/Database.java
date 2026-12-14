package ci.esatic.presentic.config;

import ci.esatic.presentic.exception.PersistanceException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Gestionnaire de connexions JDBC PostgreSQL et initialisation du schéma SQL.
 */
public class Database {
    private static final String SCHEMA_RESOURCE = "/db/schema.sql";

    private final AppConfig config;

    public Database(AppConfig config) {
        this.config = config;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUser(),
                config.getDbPassword()
        );
    }

    public void initialiserSchema() {
        String sql = lireSchemaSql();
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'initialisation du schéma PostgreSQL", e);
        }
    }

    private String lireSchemaSql() {
        try (InputStream stream = getClass().getResourceAsStream(SCHEMA_RESOURCE)) {
            if (stream == null) {
                throw new PersistanceException("Fichier de schéma introuvable : " + SCHEMA_RESOURCE);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new PersistanceException("Impossible de lire " + SCHEMA_RESOURCE, e);
        }
    }
}
