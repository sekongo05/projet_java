package ci.esatic.presentic.auth.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.auth.entity.Administrateur;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.auth.entity.Utilisateur;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour la table utilisateur (filtrage strict is_deleted = FALSE).
 */
public class UtilisateurRepository {
    private final Database database;

    public UtilisateurRepository(Database database) {
        this.database = database;
    }

    public Optional<Utilisateur> trouverParLogin(String login) {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, role, email, telephone, is_deleted "
                + "FROM utilisateur WHERE login = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUtilisateur(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche d'utilisateur par login", e);
        }
    }

    public Optional<Utilisateur> trouverParId(Integer id) {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, role, email, telephone, is_deleted "
                + "FROM utilisateur WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUtilisateur(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche d'utilisateur par id", e);
        }
    }

    public boolean existeLoginActif(String login, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM utilisateur WHERE LOWER(login) = LOWER(?) AND is_deleted = FALSE"
                : "SELECT COUNT(*) FROM utilisateur WHERE LOWER(login) = LOWER(?) AND id <> ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            if (excludeId != null) {
                statement.setInt(2, excludeId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la vérification d'unicité du login", e);
        }
    }

    private Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        if (role == Role.ADMINISTRATEUR) {
            return new Administrateur(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("login"),
                    rs.getString("mot_de_passe_hash"),
                    rs.getBoolean("is_deleted")
            );
        }
        return new Enseignant(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("login"),
                rs.getString("mot_de_passe_hash"),
                rs.getString("email"),
                rs.getString("telephone"),
                rs.getBoolean("is_deleted")
        );
    }
}
