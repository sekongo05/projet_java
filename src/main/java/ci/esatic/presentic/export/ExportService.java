package ci.esatic.presentic.export;

import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.appel.repository.FicheAppelRepository;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.exception.AccesRefuseException;
import ci.esatic.presentic.exception.MetierException;

import java.io.File;
import java.time.format.DateTimeFormatter;

/**
 * Orchestration de l'export PDF / Excel via la stratégie ExportateurFiche.
 */
public class ExportService {
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    private final FicheAppelRepository ficheAppelRepository;
    private final ExportateurFiche exportateurPdf;
    private final ExportateurFiche exportateurExcel;
    private final AppConfig appConfig;

    public ExportService(FicheAppelRepository ficheAppelRepository,
                         ExportateurFiche exportateurPdf,
                         ExportateurFiche exportateurExcel,
                         AppConfig appConfig) {
        this.ficheAppelRepository = ficheAppelRepository;
        this.exportateurPdf = exportateurPdf;
        this.exportateurExcel = exportateurExcel;
        this.appConfig = appConfig;
    }

    public File exporterEnPdf(Integer idFiche, UtilisateurDto enseignantConnecte, File destination) {
        FicheAppel fiche = chargerFicheAutorisee(idFiche, enseignantConnecte);
        File cible = destination != null ? destination : construireFichierParDefaut(fiche, "pdf");
        exportateurPdf.exporter(fiche, cible);
        return cible;
    }

    public File exporterEnExcel(Integer idFiche, UtilisateurDto enseignantConnecte, File destination) {
        FicheAppel fiche = chargerFicheAutorisee(idFiche, enseignantConnecte);
        File cible = destination != null ? destination : construireFichierParDefaut(fiche, "xlsx");
        exportateurExcel.exporter(fiche, cible);
        return cible;
    }

    private FicheAppel chargerFicheAutorisee(Integer idFiche, UtilisateurDto enseignantConnecte) {
        if (idFiche == null) {
            throw new MetierException("Identifiant de fiche manquant.");
        }
        FicheAppel fiche = ficheAppelRepository.trouverParId(idFiche)
                .orElseThrow(() -> new MetierException("Fiche d'appel introuvable."));
        if (enseignantConnecte != null
                && !fiche.getIdEnseignant().equals(enseignantConnecte.getId())) {
            throw new AccesRefuseException("Accès refusé à cette fiche d'appel.");
        }
        return fiche;
    }

    private File construireFichierParDefaut(FicheAppel fiche, String extension) {
        String exportDir = appConfig.getExportDir();
        if (exportDir == null || exportDir.isBlank()) {
            exportDir = "exports";
        }
        String classeSlug = nettoyerSlug(fiche.getClasseLibelle());
        String datePart = FILE_DATE_FORMAT.format(fiche.getDateHeure());
        String nomFichier = "fiche-" + fiche.getId() + "-" + classeSlug + "-" + datePart + "." + extension;
        return new File(exportDir, nomFichier);
    }

    private String nettoyerSlug(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "classe";
        }
        return valeur.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }
}
