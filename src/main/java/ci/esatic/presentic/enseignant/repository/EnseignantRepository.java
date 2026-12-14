package ci.esatic.presentic.enseignant.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour les enseignants (table utilisateur, role = 'ENSEIGNANT', soft delete).
 */
public class EnseignantRepository {
    private final Database database;

    public EnseignantRepository(Database database) {
        this.database = database;
    }

    public Enseignant enregistrer(Enseignant enseignant) {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe_hash, role, email, telephone) "
                + "VALUES (?, ?, ?, ?, 'ENSEIGNANT', ?, ?) RETURNING id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, enseignant.getNom());
            statement.setString(2, enseignant.getPrenom());
            statement.setString(3, enseignant.getLogin());
            statement.setString(4, enseignant.getMotDePasseHash());
            statement.setString(5, enseignant.getEmail());
            statement.setString(6, enseignant.getTelephone());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    enseignant.setId(rs.getInt("id"));
                }
                return enseignant;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement de l'enseignant", e);
        }
    }

    public void modifier(Enseignant enseignant) {
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, login = ?, email = ?, telephone = ? "
                + "WHERE id = ? AND role = 'ENSEIGNANT' AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, enseignant.getNom());
            statement.setString(2, enseignant.getPrenom());
            statement.setString(3, enseignant.getLogin());
            statement.setString(4, enseignant.getEmail());
            statement.setString(5, enseignant.getTelephone());
            statement.setInt(6, enseignant.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la modification de l'enseignant", e);
        }
    }

    public void modifierMotDePasse(Integer id, String nouveauHash) {
        String sql = "UPDATE utilisateur SET mot_de_passe_hash = ? "
                + "WHERE id = ? AND role = 'ENSEIGNANT' AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nouveauHash);
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la mise à jour du mot de passe", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE utilisateur SET is_deleted = TRUE "
                + "WHERE id = ? AND role = 'ENSEIGNANT' AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de l'enseignant", e);
        }
    }

    public Optional<Enseignant> trouverParId(Integer id) {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, email, telephone, is_deleted "
                + "FROM utilisateur WHERE id = ? AND role = 'ENSEIGNANT' AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEnseignant(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de l'enseignant", e);
        }
    }

    public List<Enseignant> trouverTous() {
        String sql = "SELECT id, nom, prenom, login, mot_de_passe_hash, email, telephone, is_deleted "
                + "FROM utilisateur WHERE role = 'ENSEIGNANT' AND is_deleted = FALSE ORDER BY nom, prenom";
        List<Enseignant> enseignants = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                enseignants.add(mapEnseignant(rs));
            }
            return enseignants;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des enseignants", e);
        }
    }

    private Enseignant mapEnseignant(ResultSet rs) throws SQLException {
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
