package ci.esatic.presentic.parametre.service;

import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.parametre.dto.ParametreDto;
import ci.esatic.presentic.parametre.repository.ParametreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests d'intégration pour la persistance et la validation des paramètres de l'établissement.
 */
class ParametreServiceTest {
    private Database database;
    private AppConfig appConfig;
    private ParametreService parametreService;

    @BeforeEach
    void setUp() throws Exception {
        appConfig = new AppConfig();
        database = new Database(appConfig);
        database.initialiserSchema();
        try (Connection conn = database.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("TRUNCATE TABLE parametre");
        }
        parametreService = new ParametreService(new ParametreRepository(database), appConfig);
    }

    @Test
    void enregistrerEtRechargerDepuisNouvelleConfig() {
        ParametreDto dto = new ParametreDto(
                "INPHB",
                "Institut National Polytechnique",
                "Excellence et Innovation",
                "/images/custom-logo.png",
                "exports_custom",
                "08h00 - 10h00, 10h15 - 12h15"
        );

        ParametreDto sauvegarde = parametreService.enregistrer(dto);
        assertEquals("INPHB", sauvegarde.getEcoleSigle());
        assertEquals("INPHB", appConfig.getEcoleSigle());
        assertEquals("Excellence et Innovation", appConfig.getEcoleSlogan());
        assertEquals(2, appConfig.getListeCreneaux().size());

        AppConfig nouvelleConfig = new AppConfig();
        ParametreService autreService = new ParametreService(new ParametreRepository(database), nouvelleConfig);
        autreService.chargerEtAppliquerDepuisBase();

        assertEquals("INPHB", nouvelleConfig.getEcoleSigle());
        assertEquals("Institut National Polytechnique", nouvelleConfig.getEcoleNom());
        assertEquals("Excellence et Innovation", nouvelleConfig.getEcoleSlogan());
        assertEquals("/images/custom-logo.png", nouvelleConfig.getEcoleLogo());
        assertEquals("exports_custom", nouvelleConfig.getExportDir());
        assertEquals("08h00 - 10h00, 10h15 - 12h15", nouvelleConfig.getSeancesCreneaux());
    }

    @Test
    void rejeterChampsObligatoiresVides() {
        ParametreDto sigleVide = new ParametreDto("   ", "Nom", "Slogan", "", "exports", "07h30 - 10h00");
        assertThrows(MetierException.class, () -> parametreService.enregistrer(sigleVide));

        ParametreDto nomVide = new ParametreDto("SIGLE", "", "Slogan", "", "exports", "07h30 - 10h00");
        assertThrows(MetierException.class, () -> parametreService.enregistrer(nomVide));

        ParametreDto exportVide = new ParametreDto("SIGLE", "Nom", "Slogan", "", " ", "07h30 - 10h00");
        assertThrows(MetierException.class, () -> parametreService.enregistrer(exportVide));

        ParametreDto creneauxVides = new ParametreDto("SIGLE", "Nom", "Slogan", "", "exports", " ");
        assertThrows(MetierException.class, () -> parametreService.enregistrer(creneauxVides));
    }

    @Test
    void reinitialiserRestaureValeursParDefaut() {
        parametreService.enregistrer(new ParametreDto(
                "TEST", "Test Ecole", "Mon Slogan", "", "out", "08h00 - 12h00"));
        assertEquals("TEST", appConfig.getEcoleSigle());

        ParametreDto defaut = parametreService.reinitialiserParDefaut();
        assertEquals("ESATIC", defaut.getEcoleSigle());
        assertEquals("ESATIC", appConfig.getEcoleSigle());
        assertEquals("Plateforme académique", appConfig.getEcoleSlogan());
        assertEquals(3, appConfig.getListeCreneaux().size());
    }
}
