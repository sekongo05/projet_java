package ci.esatic.presentic.appel.repository;

import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Accès JDBC PostgreSQL pour la table fiche_appel (enregistrement transactionnel).
 */
public class FicheAppelRepository {
    private final Database database;
    private final LignePresenceRepository lignePresenceRepository;

    public FicheAppelRepository(Database database,
                                LignePresenceRepository lignePresenceRepository) {
        this.database = database;
        this.lignePresenceRepository = lignePresenceRepository;
    }

    public FicheAppel enregistrer(FicheAppel fiche) {
        String sql = "INSERT INTO fiche_appel "
                + "(date_heure, id_enseignant, id_classe, id_matiere, "
                + "enseignant_nom_complet, classe_libelle, matiere_libelle, creneau_horaire) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setTimestamp(1, Timestamp.valueOf(fiche.getDateHeure()));
                statement.setInt(2, fiche.getIdEnseignant());
                if (fiche.getIdClasse() != null) {
                    statement.setInt(3, fiche.getIdClasse());
                } else {
                    statement.setNull(3, Types.INTEGER);
                }
                if (fiche.getIdMatiere() != null) {
                    statement.setInt(4, fiche.getIdMatiere());
                } else {
                    statement.setNull(4, Types.INTEGER);
                }
                statement.setString(5, fiche.getEnseignantNomComplet());
                statement.setString(6, fiche.getClasseLibelle());
                statement.setString(7, fiche.getMatiereLibelle());
                statement.setString(8, fiche.getCreneauHoraire());

                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        fiche.setId(rs.getInt("id"));
                    }
                }
                lignePresenceRepository.enregistrerLignes(connection, fiche.getId(), fiche.getLignes());
                connection.commit();
                return trouverParId(fiche.getId()).orElse(fiche);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistanceException("L'appel n'a pas pu être enregistré", e);
        }
    }

    public Optional<FicheAppel> trouverParId(Integer id) {
        String sql = "SELECT id, date_heure, id_enseignant, id_classe, id_matiere, "
                + "enseignant_nom_complet, classe_libelle, matiere_libelle, creneau_horaire, is_deleted "
                + "FROM fiche_appel WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    FicheAppel fiche = mapFiche(rs);
                    fiche.setLignes(lignePresenceRepository.trouverParFicheAppel(fiche.getId()));
                    return Optional.of(fiche);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la recherche de la fiche d'appel", e);
        }
    }

    public List<FicheAppel> trouverParEnseignant(Integer idEnseignant) {
        String sql = "SELECT id, date_heure, id_enseignant, id_classe, id_matiere, "
                + "enseignant_nom_complet, classe_libelle, matiere_libelle, creneau_horaire, is_deleted "
                + "FROM fiche_appel WHERE id_enseignant = ? AND is_deleted = FALSE "
                + "ORDER BY date_heure DESC, id DESC";
        return executerListe(sql, idEnseignant);
    }

    public List<FicheAppel> trouverToutes() {
        String sql = "SELECT id, date_heure, id_enseignant, id_classe, id_matiere, "
                + "enseignant_nom_complet, classe_libelle, matiere_libelle, creneau_horaire, is_deleted "
                + "FROM fiche_appel WHERE is_deleted = FALSE "
                + "ORDER BY date_heure DESC, id DESC";
        return executerListe(sql, null);
    }

    private List<FicheAppel> executerListe(String sql, Integer idEnseignant) {
        List<FicheAppel> fiches = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (idEnseignant != null) {
                statement.setInt(1, idEnseignant);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    FicheAppel fiche = mapFiche(rs);
                    fiche.setLignes(lignePresenceRepository.trouverParFicheAppel(fiche.getId()));
                    fiches.add(fiche);
                }
                return fiches;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement de l'historique des appels", e);
        }
    }

    public void supprimerLogiquement(Integer id) {
        String sql = "UPDATE fiche_appel SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de la suppression logique de la fiche", e);
        }
    }

    private FicheAppel mapFiche(ResultSet rs) throws SQLException {
        Integer idClasse = rs.getObject("id_classe") != null ? rs.getInt("id_classe") : null;
        Integer idMatiere = rs.getObject("id_matiere") != null ? rs.getInt("id_matiere") : null;
        return new FicheAppel(
                rs.getInt("id"),
                rs.getTimestamp("date_heure").toLocalDateTime(),
                rs.getInt("id_enseignant"),
                idClasse,
                idMatiere,
                rs.getString("enseignant_nom_complet"),
                rs.getString("classe_libelle"),
                rs.getString("matiere_libelle"),
                rs.getString("creneau_horaire"),
                rs.getBoolean("is_deleted")
        );
    }
}
