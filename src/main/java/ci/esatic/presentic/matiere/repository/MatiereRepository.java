package ci.esatic.presentic.matiere.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.matiere.entity.Matiere;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour la table matiere (CRUD + soft delete).
 */
public class MatiereRepository {
    private final Database database;

    public MatiereRepository(Database database) {
        this.database = database;
    }

    public Matiere enregistrer(Matiere matiere) {
        String sql = "INSERT INTO matiere (code, libelle) VALUES (?, ?) RETURNING id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, matiere.getCode());
            statement.setString(2, matiere.getLibelle());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    matiere.setId(rs.getInt("id"));
                }
                return matiere;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement de la matière", e);
        }
    }

    public void modifier(Matiere matiere) {
        String sql = "UPDATE matiere SET code = ?, libelle = ? WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, matiere.getCode());
            statement.setString(2, matiere.getLibelle());
            statement.setInt(3, matiere.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la modification de la matière", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE matiere SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de la matière", e);
        }
    }

    public Optional<Matiere> trouverParId(Integer id) {
        String sql = "SELECT id, code, libelle, is_deleted FROM matiere WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapMatiere(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de la matière", e);
        }
    }

    public List<Matiere> trouverTous() {
        String sql = "SELECT id, code, libelle, is_deleted FROM matiere WHERE is_deleted = FALSE ORDER BY code";
        List<Matiere> matieres = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                matieres.add(mapMatiere(rs));
            }
            return matieres;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des matières", e);
        }
    }

    public boolean existeCodeActif(String code, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM matiere WHERE LOWER(code) = LOWER(?) AND is_deleted = FALSE"
                : "SELECT COUNT(*) FROM matiere WHERE LOWER(code) = LOWER(?) AND id <> ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            if (excludeId != null) {
                statement.setInt(2, excludeId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la vérification du code matière", e);
        }
    }

    private Matiere mapMatiere(ResultSet rs) throws SQLException {
        return new Matiere(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("libelle"),
                rs.getBoolean("is_deleted")
        );
    }
}
