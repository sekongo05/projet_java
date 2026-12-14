package ci.esatic.presentic.appel.repository;

import ci.esatic.presentic.appel.entity.LignePresence;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.enums.StatutPresence;
import ci.esatic.presentic.exception.PersistanceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès JDBC PostgreSQL pour la table ligne_presence (même Connection transactionnelle).
 */
public class LignePresenceRepository {
    private final Database database;

    public LignePresenceRepository(Database database) {
        this.database = database;
    }

    public void enregistrerLignes(Connection connection, Integer idFicheAppel,
                                  List<LignePresence> lignes) throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO ligne_presence (id_fiche_appel, matricule, nom, prenom, statut) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (LignePresence ligne : lignes) {
                ligne.setIdFicheAppel(idFicheAppel);
                statement.setInt(1, idFicheAppel);
                statement.setString(2, ligne.getMatricule());
                statement.setString(3, ligne.getNom());
                statement.setString(4, ligne.getPrenom());
                statement.setString(5, ligne.getStatut().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public List<LignePresence> trouverParFicheAppel(Integer idFicheAppel) {
        String sql = "SELECT id, id_fiche_appel, matricule, nom, prenom, statut, is_deleted "
                + "FROM ligne_presence WHERE id_fiche_appel = ? AND is_deleted = FALSE "
                + "ORDER BY nom, prenom";
        List<LignePresence> lignes = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idFicheAppel);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    lignes.add(mapLigne(rs));
                }
                return lignes;
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors du chargement des lignes de présence", e);
        }
    }

    private LignePresence mapLigne(ResultSet rs) throws SQLException {
        return new LignePresence(
                rs.getInt("id"),
                rs.getInt("id_fiche_appel"),
                rs.getString("matricule"),
                rs.getString("nom"),
                rs.getString("prenom"),
                StatutPresence.valueOf(rs.getString("statut")),
                rs.getBoolean("is_deleted")
        );
    }
}
