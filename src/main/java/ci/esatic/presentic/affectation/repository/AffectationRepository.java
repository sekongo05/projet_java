package ci.esatic.presentic.affectation.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.affectation.entity.Affectation;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.enseignant.entity.Enseignant;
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
 * Accès JDBC PostgreSQL pour la table affectation (unicité classe/matière + soft delete).
 */
public class AffectationRepository {
    private static final String BASE_SELECT =
            "SELECT a.id, a.is_deleted, "
                    + "c.id AS c_id, c.code AS c_code, c.libelle AS c_libelle, c.annee_academique AS c_annee, "
                    + "m.id AS m_id, m.code AS m_code, m.libelle AS m_libelle, "
                    + "u.id AS u_id, u.nom AS u_nom, u.prenom AS u_prenom, u.login AS u_login, "
                    + "u.email AS u_email, u.telephone AS u_tel "
                    + "FROM affectation a "
                    + "JOIN classe c ON c.id = a.id_classe AND c.is_deleted = FALSE "
                    + "JOIN matiere m ON m.id = a.id_matiere AND m.is_deleted = FALSE "
                    + "JOIN utilisateur u ON u.id = a.id_enseignant AND u.is_deleted = FALSE ";

    private final Database database;

    public AffectationRepository(Database database) {
        this.database = database;
    }

    public Affectation enregistrer(Affectation affectation) {
        String sql = "INSERT INTO affectation (id_classe, id_matiere, id_enseignant) "
                + "VALUES (?, ?, ?) RETURNING id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, affectation.getClasse().getId());
            statement.setInt(2, affectation.getMatiere().getId());
            statement.setInt(3, affectation.getEnseignant().getId());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    affectation.setId(rs.getInt("id"));
                }
                return affectation;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement de l'affectation", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE affectation SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de l'affectation", e);
        }
    }

    public boolean existePour(Integer idClasse, Integer idMatiere) {
        String sql = "SELECT COUNT(*) FROM affectation "
                + "WHERE id_classe = ? AND id_matiere = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idClasse);
            statement.setInt(2, idMatiere);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la vérification d'affectation existante", e);
        }
    }

    public Optional<Affectation> trouverParId(Integer id) {
        String sql = BASE_SELECT + "WHERE a.id = ? AND a.is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapAffectation(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de l'affectation", e);
        }
    }

    public List<Affectation> trouverTous() {
        String sql = BASE_SELECT + "WHERE a.is_deleted = FALSE ORDER BY c.code, m.libelle";
        List<Affectation> affectations = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                affectations.add(mapAffectation(rs));
            }
            return affectations;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des affectations", e);
        }
    }

    public List<Affectation> trouverParEnseignant(Integer idEnseignant) {
        String sql = BASE_SELECT + "WHERE a.id_enseignant = ? AND a.is_deleted = FALSE ORDER BY c.code, m.libelle";
        List<Affectation> affectations = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idEnseignant);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    affectations.add(mapAffectation(rs));
                }
                return affectations;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des affectations de l'enseignant", e);
        }
    }

    public List<Affectation> trouverParClasse(Integer idClasse) {
        String sql = BASE_SELECT + "WHERE a.id_classe = ? AND a.is_deleted = FALSE ORDER BY m.libelle";
        List<Affectation> affectations = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idClasse);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    affectations.add(mapAffectation(rs));
                }
                return affectations;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des affectations de la classe", e);
        }
    }

    private Affectation mapAffectation(ResultSet rs) throws SQLException {
        Classe classe = new Classe(
                rs.getInt("c_id"),
                rs.getString("c_code"),
                rs.getString("c_libelle"),
                rs.getString("c_annee"),
                false
        );
        Matiere matiere = new Matiere(
                rs.getInt("m_id"),
                rs.getString("m_code"),
                rs.getString("m_libelle"),
                false
        );
        Enseignant enseignant = new Enseignant(
                rs.getInt("u_id"),
                rs.getString("u_nom"),
                rs.getString("u_prenom"),
                rs.getString("u_login"),
                null,
                rs.getString("u_email"),
                rs.getString("u_tel"),
                false
        );
        return new Affectation(
                rs.getInt("id"),
                classe,
                matiere,
                enseignant,
                rs.getBoolean("is_deleted")
        );
    }
}
