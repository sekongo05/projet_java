package ci.esatic.presentic.config;

import ci.esatic.presentic.affectation.controller.AffectationController;
import ci.esatic.presentic.classe.controller.ClasseController;
import ci.esatic.presentic.enseignant.controller.EnseignantController;
import ci.esatic.presentic.etudiant.controller.EtudiantController;
import ci.esatic.presentic.auth.controller.LoginController;
import ci.esatic.presentic.matiere.controller.MatiereController;
import ci.esatic.presentic.affectation.repository.AffectationRepository;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.enseignant.repository.EnseignantRepository;
import ci.esatic.presentic.etudiant.repository.EtudiantRepository;
import ci.esatic.presentic.matiere.repository.MatiereRepository;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.affectation.service.AffectationService;
import ci.esatic.presentic.auth.service.AuthService;
import ci.esatic.presentic.classe.service.ClasseService;
import ci.esatic.presentic.enseignant.service.EnseignantService;
import ci.esatic.presentic.etudiant.service.EtudiantService;
import ci.esatic.presentic.matiere.service.MatiereService;
import ci.esatic.presentic.affectation.transformer.AffectationTransformer;
import ci.esatic.presentic.appel.controller.AppelController;
import ci.esatic.presentic.appel.controller.HistoriqueController;
import ci.esatic.presentic.appel.repository.FicheAppelRepository;
import ci.esatic.presentic.appel.repository.LignePresenceRepository;
import ci.esatic.presentic.appel.service.AppelService;
import ci.esatic.presentic.appel.transformer.FicheAppelTransformer;
import ci.esatic.presentic.appel.transformer.LignePresenceTransformer;
import ci.esatic.presentic.classe.transformer.ClasseTransformer;
import ci.esatic.presentic.enseignant.transformer.EnseignantTransformer;
import ci.esatic.presentic.etudiant.transformer.EtudiantTransformer;
import ci.esatic.presentic.export.ExportService;
import ci.esatic.presentic.export.ExportateurExcel;
import ci.esatic.presentic.export.ExportateurFiche;
import ci.esatic.presentic.export.ExportateurPDF;
import ci.esatic.presentic.matiere.transformer.MatiereTransformer;
import ci.esatic.presentic.auth.transformer.UtilisateurTransformer;
import ci.esatic.presentic.parametre.controller.ParametreController;
import ci.esatic.presentic.parametre.repository.ParametreRepository;
import ci.esatic.presentic.parametre.service.ParametreService;

/**
 * Conteneur d'injection de dépendances manuel : instancie et câble toutes les couches.
 */
public class AppContext {
    private final AppConfig appConfig;
    private final Database database;
    private final DataInitializer dataInitializer;

    private final UtilisateurRepository utilisateurRepository;
    private final ClasseRepository classeRepository;
    private final MatiereRepository matiereRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final AffectationRepository affectationRepository;
    private final LignePresenceRepository lignePresenceRepository;
    private final FicheAppelRepository ficheAppelRepository;
    private final ParametreRepository parametreRepository;

    private final AuthService authService;
    private final ClasseService classeService;
    private final MatiereService matiereService;
    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final AffectationService affectationService;
    private final AppelService appelService;
    private final ExportService exportService;
    private final ParametreService parametreService;

    private final LoginController loginController;
    private final ClasseController classeController;
    private final MatiereController matiereController;
    private final EnseignantController enseignantController;
    private final EtudiantController etudiantController;
    private final AffectationController affectationController;
    private final AppelController appelController;
    private final HistoriqueController historiqueController;
    private final ParametreController parametreController;

    public AppContext() {
        this(new AppConfig());
    }

    public AppContext(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.database = new Database(appConfig);
        this.dataInitializer = new DataInitializer(database);

        this.utilisateurRepository = new UtilisateurRepository(database);
        this.classeRepository = new ClasseRepository(database);
        this.matiereRepository = new MatiereRepository(database);
        this.enseignantRepository = new EnseignantRepository(database);
        this.etudiantRepository = new EtudiantRepository(database);
        this.affectationRepository = new AffectationRepository(database);
        this.lignePresenceRepository = new LignePresenceRepository(database);
        this.ficheAppelRepository = new FicheAppelRepository(database, lignePresenceRepository);
        this.parametreRepository = new ParametreRepository(database);

        UtilisateurTransformer utilisateurTransformer = new UtilisateurTransformer();
        ClasseTransformer classeTransformer = new ClasseTransformer();
        MatiereTransformer matiereTransformer = new MatiereTransformer();
        EnseignantTransformer enseignantTransformer = new EnseignantTransformer();
        EtudiantTransformer etudiantTransformer = new EtudiantTransformer();
        AffectationTransformer affectationTransformer = new AffectationTransformer();
        LignePresenceTransformer lignePresenceTransformer = new LignePresenceTransformer();
        FicheAppelTransformer ficheAppelTransformer = new FicheAppelTransformer(lignePresenceTransformer);

        ExportateurFiche exportateurPdf = new ExportateurPDF(appConfig);
        ExportateurFiche exportateurExcel = new ExportateurExcel(appConfig);

        this.authService = new AuthService(utilisateurRepository, utilisateurTransformer);
        this.classeService = new ClasseService(classeRepository, classeTransformer);
        this.matiereService = new MatiereService(matiereRepository, matiereTransformer);
        this.enseignantService = new EnseignantService(
                enseignantRepository, utilisateurRepository, enseignantTransformer);
        this.etudiantService = new EtudiantService(
                etudiantRepository, classeRepository, etudiantTransformer);
        this.affectationService = new AffectationService(
                affectationRepository,
                classeRepository,
                matiereRepository,
                enseignantRepository,
                affectationTransformer,
                classeTransformer,
                matiereTransformer,
                enseignantTransformer
        );
        this.appelService = new AppelService(
                affectationRepository,
                etudiantRepository,
                ficheAppelRepository,
                affectationTransformer,
                ficheAppelTransformer
        );
        this.exportService = new ExportService(
                ficheAppelRepository,
                exportateurPdf,
                exportateurExcel,
                appConfig
        );
        this.parametreService = new ParametreService(parametreRepository, appConfig);

        this.loginController = new LoginController(authService);
        this.classeController = new ClasseController(classeService);
        this.matiereController = new MatiereController(matiereService);
        this.enseignantController = new EnseignantController(enseignantService);
        this.etudiantController = new EtudiantController(etudiantService, classeService);
        this.affectationController = new AffectationController(affectationService);
        this.appelController = new AppelController(appelService, appConfig);
        this.historiqueController = new HistoriqueController(appelService, exportService);
        this.parametreController = new ParametreController(parametreService);
    }

    public AppConfig getAppConfig() {
        return appConfig;
    }

    public Database getDatabase() {
        return database;
    }

    public DataInitializer getDataInitializer() {
        return dataInitializer;
    }

    public UtilisateurRepository getUtilisateurRepository() {
        return utilisateurRepository;
    }

    public ClasseRepository getClasseRepository() {
        return classeRepository;
    }

    public MatiereRepository getMatiereRepository() {
        return matiereRepository;
    }

    public EnseignantRepository getEnseignantRepository() {
        return enseignantRepository;
    }

    public EtudiantRepository getEtudiantRepository() {
        return etudiantRepository;
    }

    public AffectationRepository getAffectationRepository() {
        return affectationRepository;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public ClasseService getClasseService() {
        return classeService;
    }

    public MatiereService getMatiereService() {
        return matiereService;
    }

    public EnseignantService getEnseignantService() {
        return enseignantService;
    }

    public EtudiantService getEtudiantService() {
        return etudiantService;
    }

    public AffectationService getAffectationService() {
        return affectationService;
    }

    public LoginController getLoginController() {
        return loginController;
    }

    public ClasseController getClasseController() {
        return classeController;
    }

    public MatiereController getMatiereController() {
        return matiereController;
    }

    public EnseignantController getEnseignantController() {
        return enseignantController;
    }

    public EtudiantController getEtudiantController() {
        return etudiantController;
    }

    public AffectationController getAffectationController() {
        return affectationController;
    }

    public AppelController getAppelController() {
        return appelController;
    }

    public HistoriqueController getHistoriqueController() {
        return historiqueController;
    }

    public ParametreService getParametreService() {
        return parametreService;
    }

    public ParametreController getParametreController() {
        return parametreController;
    }
}
