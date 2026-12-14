package ci.esatic.presentic.config;

import ci.esatic.presentic.exception.PersistanceException;
import ci.esatic.presentic.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Initialise un jeu de données de démonstration lorsque la base est vide.
 */
public class DataInitializer {
    private final Database database;

    public DataInitializer(Database database) {
        this.database = database;
    }

    public void initialiserSiVide() {
        try (Connection connection = database.getConnection()) {
            if (!tableEstVide(connection)) {
                return;
            }
            connection.setAutoCommit(false);
            try {
                insererJeuInitial(connection);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistanceException("Erreur lors de l'initialisation des données de démonstration", e);
        }
    }

    private boolean tableEstVide(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private void insererJeuInitial(Connection connection) throws SQLException {
        insererUtilisateur(connection, "ADMIN", "Système", "admin",
                PasswordHasher.hacher("admin123"), "ADMINISTRATEUR", null, null);
        int idKouassi = insererUtilisateur(connection, "KOUASSI", "Yao", "kouassi",
                PasswordHasher.hacher("prof123"), "ENSEIGNANT",
                "kouassi.yao@esatic.ci", "+225 07 01 02 03 04");
        int idKonan = insererUtilisateur(connection, "KONAN", "Ahou", "konan",
                PasswordHasher.hacher("prof123"), "ENSEIGNANT",
                "konan.ahou@esatic.ci", "+225 05 11 22 33 44");

        int idDasi = insererClasse(connection, "L3-DASI", "Licence 3 DASI", "2026-2027");
        int idSrit = insererClasse(connection, "L3-SRIT", "Licence 3 SRIT", "2026-2027");

        int idJava = insererMatiere(connection, "POO-JAVA", "Programmation Orientée Objet Java");
        int idUml = insererMatiere(connection, "UML-MOD", "Modélisation UML");
        int idBd = insererMatiere(connection, "BD-PG", "Bases de Données PostgreSQL");
        int idReseau = insererMatiere(connection, "RES-ADV", "Réseaux Avancés");

        insererEtudiant(connection, "ETU-2026-001", "DIALLO", "Aminata", idDasi);
        insererEtudiant(connection, "ETU-2026-002", "KONE", "Ibrahim", idDasi);
        insererEtudiant(connection, "ETU-2026-003", "TRAORE", "Mariam", idDasi);
        insererEtudiant(connection, "ETU-2026-004", "YAO", "Jean-Marc", idDasi);
        insererEtudiant(connection, "ETU-2026-005", "BAMBA", "Fatoumata", idDasi);
        insererEtudiant(connection, "ETU-2026-006", "N'GUESSAN", "Kévin", idSrit);
        insererEtudiant(connection, "ETU-2026-007", "COULIBALY", "Salimata", idSrit);
        insererEtudiant(connection, "ETU-2026-008", "AKA", "Emmanuel", idSrit);
        insererEtudiant(connection, "ETU-2026-009", "TOURE", "Oumar", idSrit);
        insererEtudiant(connection, "ETU-2026-010", "OUATTARA", "Chloé", idSrit);

        insererAffectation(connection, idDasi, idJava, idKouassi);
        insererAffectation(connection, idDasi, idUml, idKouassi);
        insererAffectation(connection, idDasi, idBd, idKonan);
        insererAffectation(connection, idSrit, idReseau, idKonan);

        int idFiche = insererFicheExemple(connection, idKouassi, idDasi, idJava,
                "Yao KOUASSI", "Licence 3 DASI", "Programmation Orientée Objet Java");
        insererLigneExemple(connection, idFiche, "ETU-2026-001", "DIALLO", "Aminata", "PRESENT");
        insererLigneExemple(connection, idFiche, "ETU-2026-002", "KONE", "Ibrahim", "PRESENT");
        insererLigneExemple(connection, idFiche, "ETU-2026-003", "TRAORE", "Mariam", "ABSENT");
        insererLigneExemple(connection, idFiche, "ETU-2026-004", "YAO", "Jean-Marc", "PRESENT");
        insererLigneExemple(connection, idFiche, "ETU-2026-005", "BAMBA", "Fatoumata", "PRESENT");
    }

    private int insererUtilisateur(Connection conn, String nom, String prenom, String login,
                                   String hash, String role, String email, String tel) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe_hash, role, email, telephone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, login);
            ps.setString(4, hash);
            ps.setString(5, role);
            ps.setString(6, email);
            ps.setString(7, tel);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insererClasse(Connection conn, String code, String libelle, String annee) throws SQLException {
        String sql = "INSERT INTO classe (code, libelle, annee_academique) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, libelle);
            ps.setString(3, annee);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insererMatiere(Connection conn, String code, String libelle) throws SQLException {
        String sql = "INSERT INTO matiere (code, libelle) VALUES (?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, libelle);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insererEtudiant(Connection conn, String matricule, String nom,
                                 String prenom, int idClasse) throws SQLException {
        String sql = "INSERT INTO etudiant (matricule, nom, prenom, id_classe) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            ps.setString(2, nom);
            ps.setString(3, prenom);
            ps.setInt(4, idClasse);
            ps.executeUpdate();
        }
    }

    private void insererAffectation(Connection conn, int idClasse, int idMatiere,
                                    int idEnseignant) throws SQLException {
        String sql = "INSERT INTO affectation (id_classe, id_matiere, id_enseignant) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClasse);
            ps.setInt(2, idMatiere);
            ps.setInt(3, idEnseignant);
            ps.executeUpdate();
        }
    }

    private int insererFicheExemple(Connection conn, int idEnseignant, int idClasse, int idMatiere,
                                    String ensNom, String classeLib, String matiereLib) throws SQLException {
        String sql = "INSERT INTO fiche_appel "
                + "(date_heure, id_enseignant, id_classe, id_matiere, "
                + "enseignant_nom_complet, classe_libelle, matiere_libelle) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
            ps.setInt(2, idEnseignant);
            ps.setInt(3, idClasse);
            ps.setInt(4, idMatiere);
            ps.setString(5, ensNom);
            ps.setString(6, classeLib);
            ps.setString(7, matiereLib);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insererLigneExemple(Connection conn, int idFiche, String matricule,
                                     String nom, String prenom, String statut) throws SQLException {
        String sql = "INSERT INTO ligne_presence (id_fiche_appel, matricule, nom, prenom, statut) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFiche);
            ps.setString(2, matricule);
            ps.setString(3, nom);
            ps.setString(4, prenom);
            ps.setString(5, statut);
            ps.executeUpdate();
        }
    }
}
