package ci.esatic.presentic.affectation.service;

import ci.esatic.presentic.classe.service.ClasseService;
import ci.esatic.presentic.matiere.service.MatiereService;
import ci.esatic.presentic.enseignant.service.EnseignantService;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.exception.AffectationExistanteException;
import ci.esatic.presentic.affectation.repository.AffectationRepository;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.enseignant.repository.EnseignantRepository;
import ci.esatic.presentic.matiere.repository.MatiereRepository;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.affectation.transformer.AffectationTransformer;
import ci.esatic.presentic.classe.transformer.ClasseTransformer;
import ci.esatic.presentic.enseignant.transformer.EnseignantTransformer;
import ci.esatic.presentic.matiere.transformer.MatiereTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests d'intégration d'unicité (classe, matière) et de ré-affectation après soft delete.
 */
class AffectationServiceTest {
    private ClasseService classeService;
    private MatiereService matiereService;
    private EnseignantService enseignantService;
    private AffectationService affectationService;

    @BeforeEach
    void setUp() throws Exception {
        Database database = new Database(new AppConfig());
        database.initialiserSchema();
        try (Connection conn = database.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("TRUNCATE TABLE ligne_presence, fiche_appel, affectation, "
                    + "etudiant, matiere, classe, utilisateur RESTART IDENTITY CASCADE");
        }

        ClasseRepository classeRepo = new ClasseRepository(database);
        MatiereRepository matiereRepo = new MatiereRepository(database);
        EnseignantRepository ensRepo = new EnseignantRepository(database);
        UtilisateurRepository userRepo = new UtilisateurRepository(database);
        AffectationRepository affRepo = new AffectationRepository(database);

        ClasseTransformer classeTx = new ClasseTransformer();
        MatiereTransformer matiereTx = new MatiereTransformer();
        EnseignantTransformer ensTx = new EnseignantTransformer();

        classeService = new ClasseService(classeRepo, classeTx);
        matiereService = new MatiereService(matiereRepo, matiereTx);
        enseignantService = new EnseignantService(ensRepo, userRepo, ensTx);
        affectationService = new AffectationService(
                affRepo, classeRepo, matiereRepo, ensRepo,
                new AffectationTransformer(), classeTx, matiereTx, ensTx
        );
    }

    @Test
    void uniciteClasseMatiereEtReaffectationApresSoftDelete() {
        ClasseDto dasi = classeService.creer(new ClasseDto(null, "L3-DASI", "Licence 3 DASI", "2026-2027"));
        ClasseDto srit = classeService.creer(new ClasseDto(null, "L3-SRIT", "Licence 3 SRIT", "2026-2027"));
        MatiereDto java = matiereService.creer(new MatiereDto(null, "POO-JAVA", "POO Java"));

        EnseignantDto prof1 = enseignantService.creer(
                new EnseignantDto(null, "KOUASSI", "Yao", "kouassi", null, null),
                "secret123"
        );
        EnseignantDto prof2 = enseignantService.creer(
                new EnseignantDto(null, "KONAN", "Ahou", "konan", null, null),
                "secret123"
        );

        AffectationDto premiere = affectationService.affecterEnseignant(
                dasi.getId(), java.getId(), prof1.getId()
        );
        assertNotNull(premiere.getId());

        // Même classe + même matière -> refus
        assertThrows(
                AffectationExistanteException.class,
                () -> affectationService.affecterEnseignant(dasi.getId(), java.getId(), prof2.getId())
        );

        // Autre classe + même matière -> autorisé
        AffectationDto autreClasse = affectationService.affecterEnseignant(
                srit.getId(), java.getId(), prof2.getId()
        );
        assertNotNull(autreClasse.getId());

        // Après soft delete sur L3-DASI, un nouvel enseignant peut être affecté
        affectationService.supprimer(premiere.getId());
        AffectationDto reaffectee = affectationService.affecterEnseignant(
                dasi.getId(), java.getId(), prof2.getId()
        );
        assertNotNull(reaffectee.getId());

        List<AffectationDto> pourProf2 = affectationService.listerParEnseignant(prof2.getId());
        assertEquals(2, pourProf2.size());
    }
}
