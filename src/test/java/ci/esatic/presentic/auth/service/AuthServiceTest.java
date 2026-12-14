package ci.esatic.presentic.auth.service;

import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.auth.transformer.UtilisateurTransformer;
import ci.esatic.presentic.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests d'intégration d'authentification BCrypt et rejet des comptes soft-deleted.
 */
class AuthServiceTest {
    private Database database;
    private AuthService authService;

    @BeforeEach
    void setUp() throws Exception {
        database = new Database(new AppConfig());
        database.initialiserSchema();
        try (Connection conn = database.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("TRUNCATE TABLE ligne_presence, fiche_appel, affectation, "
                    + "etudiant, matiere, classe, utilisateur RESTART IDENTITY CASCADE");
        }
        authService = new AuthService(new UtilisateurRepository(database), new UtilisateurTransformer());
    }

    @Test
    void authentificationReussieAdminEtEnseignant() throws Exception {
        insererUtilisateur("ADMIN", "Système", "admin", "admin123", "ADMINISTRATEUR", false);
        insererUtilisateur("KOUASSI", "Yao", "kouassi", "prof123", "ENSEIGNANT", false);

        UtilisateurDto admin = authService.authentifier("admin", "admin123");
        assertNotNull(admin.getId());
        assertEquals(Role.ADMINISTRATEUR, admin.getRole());

        UtilisateurDto enseignant = authService.authentifier("kouassi", "prof123");
        assertEquals(Role.ENSEIGNANT, enseignant.getRole());
        assertEquals("Yao KOUASSI", enseignant.getNomComplet());
    }

    @Test
    void echecMotDePasseIncorrectOuLoginInconnu() throws Exception {
        insererUtilisateur("ADMIN", "Système", "admin", "admin123", "ADMINISTRATEUR", false);

        assertThrows(MetierException.class, () -> authService.authentifier("admin", "mauvais"));
        assertThrows(MetierException.class, () -> authService.authentifier("inconnu", "admin123"));
        assertThrows(MetierException.class, () -> authService.authentifier("", "admin123"));
    }

    @Test
    void utilisateurSoftDeletedEstRejete() throws Exception {
        insererUtilisateur("KONAN", "Ahou", "konan", "prof123", "ENSEIGNANT", true);

        assertThrows(MetierException.class, () -> authService.authentifier("konan", "prof123"));
    }

    private void insererUtilisateur(String nom, String prenom, String login,
                                    String mdp, String role, boolean deleted) throws Exception {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe_hash, role, is_deleted) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, login);
            ps.setString(4, PasswordHasher.hacher(mdp));
            ps.setString(5, role);
            ps.setBoolean(6, deleted);
            ps.executeUpdate();
        }
    }
}
