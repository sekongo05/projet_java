package ci.esatic.presentic.parametre.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * Accès JDBC PostgreSQL pour les paramètres de l'établissement (table parametre).
 */
public class ParametreRepository {
    private final Database database;

    public ParametreRepository(Database database) {
        this.database = database;
    }

    public Map<String, String> chargerTout() {
        String sql = "SELECT cle, valeur FROM parametre";
        Map<String, String> result = new HashMap<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("cle"), rs.getString("valeur"));
            }
            return result;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des paramètres", e);
        }
    }

    public void sauvegarderTout(Map<String, String> parametres) {
        String sql = "INSERT INTO parametre (cle, valeur) VALUES (?, ?) "
                + "ON CONFLICT (cle) DO UPDATE SET valeur = EXCLUDED.valeur";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Map.Entry<String, String> entry : parametres.entrySet()) {
                    statement.setString(1, entry.getKey());
                    statement.setString(2, entry.getValue() == null ? "" : entry.getValue());
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement des paramètres", e);
        }
    }

    public void supprimerTout() {
        String sql = "DELETE FROM parametre";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la réinitialisation des paramètres", e);
        }
    }
}
