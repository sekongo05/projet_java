package ci.esatic.presentic.classe.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour la table classe (CRUD + soft delete).
 */
public class ClasseRepository {
    private final Database database;

    public ClasseRepository(Database database) {
        this.database = database;
    }

    public Classe enregistrer(Classe classe) {
        String sql = "INSERT INTO classe (code, libelle, annee_academique) VALUES (?, ?, ?) RETURNING id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classe.getCode());
            statement.setString(2, classe.getLibelle());
            statement.setString(3, classe.getAnneeAcademique());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    classe.setId(rs.getInt("id"));
                }
                return classe;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement de la classe", e);
        }
    }

    public void modifier(Classe classe) {
        String sql = "UPDATE classe SET code = ?, libelle = ?, annee_academique = ? "
                + "WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, classe.getCode());
            statement.setString(2, classe.getLibelle());
            statement.setString(3, classe.getAnneeAcademique());
            statement.setInt(4, classe.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la modification de la classe", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE classe SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de la classe", e);
        }
    }

    public Optional<Classe> trouverParId(Integer id) {
        String sql = "SELECT id, code, libelle, annee_academique, is_deleted "
                + "FROM classe WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapClasse(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de la classe", e);
        }
    }

    public List<Classe> trouverTous() {
        String sql = "SELECT id, code, libelle, annee_academique, is_deleted "
                + "FROM classe WHERE is_deleted = FALSE ORDER BY code";
        List<Classe> classes = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                classes.add(mapClasse(rs));
            }
            return classes;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des classes", e);
        }
    }

    public boolean existeCodeActif(String code, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM classe WHERE LOWER(code) = LOWER(?) AND is_deleted = FALSE"
                : "SELECT COUNT(*) FROM classe WHERE LOWER(code) = LOWER(?) AND id <> ? AND is_deleted = FALSE";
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
            throw new PersistanceException("Erreur lors de la vérification du code classe", e);
        }
    }

    private Classe mapClasse(ResultSet rs) throws SQLException {
        return new Classe(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("libelle"),
                rs.getString("annee_academique"),
                rs.getBoolean("is_deleted")
        );
    }
}
