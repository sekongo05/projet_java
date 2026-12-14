package ci.esatic.presentic.appel.service;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.affectation.repository.AffectationRepository;
import ci.esatic.presentic.affectation.service.AffectationService;
import ci.esatic.presentic.affectation.transformer.AffectationTransformer;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.LigneAppelDto;
import ci.esatic.presentic.appel.repository.FicheAppelRepository;
import ci.esatic.presentic.appel.repository.LignePresenceRepository;
import ci.esatic.presentic.appel.transformer.FicheAppelTransformer;
import ci.esatic.presentic.appel.transformer.LignePresenceTransformer;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.auth.service.AuthService;
import ci.esatic.presentic.auth.transformer.UtilisateurTransformer;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.classe.service.ClasseService;
import ci.esatic.presentic.classe.transformer.ClasseTransformer;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.config.Database;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.enseignant.repository.EnseignantRepository;
import ci.esatic.presentic.enseignant.service.EnseignantService;
import ci.esatic.presentic.enseignant.transformer.EnseignantTransformer;
import ci.esatic.presentic.enums.StatutPresence;
import ci.esatic.presentic.etudiant.dto.EtudiantDto;
import ci.esatic.presentic.etudiant.repository.EtudiantRepository;
import ci.esatic.presentic.etudiant.service.EtudiantService;
import ci.esatic.presentic.etudiant.transformer.EtudiantTransformer;
import ci.esatic.presentic.exception.AccesRefuseException;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.matiere.repository.MatiereRepository;
import ci.esatic.presentic.matiere.service.MatiereService;
import ci.esatic.presentic.matiere.transformer.MatiereTransformer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests d'intégration PostgreSQL pour AppelService : contrôle d'accès enseignant,
 * multi-appels le même jour et immutabilité du snapshot figé.
 */
class AppelServiceTest {
    private ClasseService classeService;
    private MatiereService matiereService;
    private EnseignantService enseignantService;
    private EtudiantService etudiantService;
    private AffectationService affectationService;
    private AuthService authService;
    private AppelService appelService;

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
        EtudiantRepository etuRepo = new EtudiantRepository(database);
        AffectationRepository affRepo = new AffectationRepository(database);
        LignePresenceRepository ligneRepo = new LignePresenceRepository(database);
        FicheAppelRepository ficheRepo = new FicheAppelRepository(database, ligneRepo);

        ClasseTransformer classeTx = new ClasseTransformer();
        MatiereTransformer matiereTx = new MatiereTransformer();
        EnseignantTransformer ensTx = new EnseignantTransformer();
        AffectationTransformer affTx = new AffectationTransformer();

        classeService = new ClasseService(classeRepo, classeTx);
        matiereService = new MatiereService(matiereRepo, matiereTx);
        enseignantService = new EnseignantService(ensRepo, userRepo, ensTx);
        etudiantService = new EtudiantService(etuRepo, classeRepo, new EtudiantTransformer());
        affectationService = new AffectationService(
                affRepo, classeRepo, matiereRepo, ensRepo,
                affTx, classeTx, matiereTx, ensTx
        );
        authService = new AuthService(userRepo, new UtilisateurTransformer());
        appelService = new AppelService(
                affRepo, etuRepo, ficheRepo, affTx,
                new FicheAppelTransformer(new LignePresenceTransformer())
        );
    }

    @Test
    void controleAccesMultiAppelsEtImmutabiliteSnapshot() {
        ClasseDto classe = classeService.creer(
                new ClasseDto(null, "L3-DASI", "Licence 3 DASI", "2026-2027")
        );
        MatiereDto matiere = matiereService.creer(
                new MatiereDto(null, "POO-JAVA", "POO Java")
        );
        enseignantService.creer(
                new EnseignantDto(null, "KOUASSI", "Yao", "kouassi", null, null),
                "secret123"
        );
        enseignantService.creer(
                new EnseignantDto(null, "KONAN", "Ahou", "konan", null, null),
                "secret123"
        );

        UtilisateurDto prof1 = authService.authentifier("kouassi", "secret123");
        UtilisateurDto prof2 = authService.authentifier("konan", "secret123");

        EtudiantDto e1 = etudiantService.creer(
                new EtudiantDto(null, "ETU-001", "DIALLO", "Aminata", classe.getId(), null, null)
        );
        EtudiantDto e2 = etudiantService.creer(
                new EtudiantDto(null, "ETU-002", "KONE", "Ibrahim", classe.getId(), null, null)
        );

        AffectationDto aff = affectationService.affecterEnseignant(
                classe.getId(), matiere.getId(), prof1.getId()
        );

        // Un autre enseignant ne peut ni lister ni valider l'appel de ce cours
        assertThrows(
                AccesRefuseException.class,
                () -> appelService.listerEtudiantsPourAppel(aff.getId(), prof2)
        );
        assertThrows(
                AccesRefuseException.class,
                () -> appelService.enregistrerAppel(aff.getId(), List.of(e1.getId()), prof2)
        );

        // Par défaut, tous les étudiants sont non cochés (absents)
        List<LigneAppelDto> lignes = appelService.listerEtudiantsPourAppel(aff.getId(), prof1);
        assertEquals(2, lignes.size());
        assertFalse(lignes.get(0).isPresent());
        assertFalse(lignes.get(1).isPresent());

        // Premier appel : e1 présent, e2 absent
        FicheAppelDto fiche1 = appelService.enregistrerAppel(aff.getId(), List.of(e1.getId()), prof1);
        assertEquals(1, fiche1.getNombrePresents());
        assertEquals(1, fiche1.getNombreAbsents());

        // Second appel le même jour autorisé : les 2 présents
        FicheAppelDto fiche2 = appelService.enregistrerAppel(
                aff.getId(), List.of(e1.getId(), e2.getId()), prof1
        );
        assertEquals(2, fiche2.getNombrePresents());
        assertEquals(2, appelService.listerHistorique(prof1).size());

        // Soft delete d'un étudiant + renommage de la classe -> la fiche figée reste intacte
        etudiantService.supprimer(e2.getId());
        classeService.modifier(new ClasseDto(classe.getId(), "L3-DASI", "Libellé Modifié", "2026-2027"));

        FicheAppelDto ficheRelue = appelService.consulterFiche(fiche1.getId(), prof1);
        assertEquals("Licence 3 DASI", ficheRelue.getClasseLibelle());
        assertEquals(2, ficheRelue.getLignes().size());
        assertEquals(StatutPresence.ABSENT,
                ficheRelue.getLignes().stream()
                        .filter(l -> "ETU-002".equals(l.getMatricule()))
                        .findFirst()
                        .orElseThrow()
                        .getStatut());
    }
}
