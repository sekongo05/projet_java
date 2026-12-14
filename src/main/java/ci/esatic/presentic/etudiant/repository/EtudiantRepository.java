package ci.esatic.presentic.etudiant.repository;

import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.etudiant.entity.Etudiant;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour la table etudiant (CRUD + trouverParClasse + soft delete).
 */
public class EtudiantRepository {
    private static final String BASE_SELECT =
            "SELECT e.id, e.matricule, e.nom, e.prenom, e.id_classe, e.is_deleted, "
                    + "c.code AS classe_code, c.libelle AS classe_libelle, "
                    + "c.annee_academique AS classe_annee, c.is_deleted AS classe_deleted "
                    + "FROM etudiant e "
                    + "LEFT JOIN classe c ON c.id = e.id_classe AND c.is_deleted = FALSE ";

    private final Database database;

    public EtudiantRepository(Database database) {
        this.database = database;
    }

    public Etudiant enregistrer(Etudiant etudiant) {
        String sql = "INSERT INTO etudiant (matricule, nom, prenom, id_classe) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, etudiant.getMatricule());
            statement.setString(2, etudiant.getNom());
            statement.setString(3, etudiant.getPrenom());
            statement.setInt(4, etudiant.getIdClasse());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    etudiant.setId(rs.getInt("id"));
                }
                return trouverParId(etudiant.getId()).orElse(etudiant);
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'enregistrement de l'étudiant", e);
        }
    }

    public void modifier(Etudiant etudiant) {
        String sql = "UPDATE etudiant SET matricule = ?, nom = ?, prenom = ?, id_classe = ? "
                + "WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, etudiant.getMatricule());
            statement.setString(2, etudiant.getNom());
            statement.setString(3, etudiant.getPrenom());
            statement.setInt(4, etudiant.getIdClasse());
            statement.setInt(5, etudiant.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la modification de l'étudiant", e);
        }
    }

    public void affecterClasse(Integer idEtudiant, Integer idClasse) {
        String sql = "UPDATE etudiant SET id_classe = ? WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idClasse);
            statement.setInt(2, idEtudiant);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'affectation de l'étudiant à la classe", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE etudiant SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de l'étudiant", e);
        }
    }

    public Optional<Etudiant> trouverParId(Integer id) {
        String sql = BASE_SELECT + "WHERE e.id = ? AND e.is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEtudiant(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de l'étudiant", e);
        }
    }

    public List<Etudiant> trouverTous() {
        String sql = BASE_SELECT + "WHERE e.is_deleted = FALSE ORDER BY e.nom, e.prenom";
        List<Etudiant> etudiants = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                etudiants.add(mapEtudiant(rs));
            }
            return etudiants;
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des étudiants", e);
        }
    }

    public List<Etudiant> trouverParClasse(Integer idClasse) {
        String sql = BASE_SELECT + "WHERE e.id_classe = ? AND e.is_deleted = FALSE ORDER BY e.nom, e.prenom";
        List<Etudiant> etudiants = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idClasse);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    etudiants.add(mapEtudiant(rs));
                }
                return etudiants;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des étudiants de la classe", e);
        }
    }

    public boolean existeMatriculeActif(String matricule, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM etudiant WHERE LOWER(matricule) = LOWER(?) AND is_deleted = FALSE"
                : "SELECT COUNT(*) FROM etudiant WHERE LOWER(matricule) = LOWER(?) AND id <> ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, matricule);
            if (excludeId != null) {
                statement.setInt(2, excludeId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la vérification du matricule étudiant", e);
        }
    }

    private Etudiant mapEtudiant(ResultSet rs) throws SQLException {
        Etudiant etudiant = new Etudiant(
                rs.getInt("id"),
                rs.getString("matricule"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getInt("id_classe"),
                rs.getBoolean("is_deleted")
        );
        if (rs.getString("classe_code") != null) {
            Classe classe = new Classe(
                    rs.getInt("id_classe"),
                    rs.getString("classe_code"),
                    rs.getString("classe_libelle"),
                    rs.getString("classe_annee"),
                    rs.getBoolean("classe_deleted")
            );
            etudiant.setClasse(classe);
        }
        return etudiant;
    }
}
