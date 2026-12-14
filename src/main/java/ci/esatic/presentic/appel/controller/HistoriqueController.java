package ci.esatic.presentic.appel.controller;

import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.FicheAppelResumeDto;
import ci.esatic.presentic.appel.service.AppelService;
import ci.esatic.presentic.export.ExportService;
import ci.esatic.presentic.util.Session;

import java.io.File;
import java.util.List;

/**
 * Contrôleur Java pur (zéro @FXML) pour l'historique des appels et l'export PDF/Excel.
 */
public class HistoriqueController {
    private final AppelService appelService;
    private final ExportService exportService;

    public HistoriqueController(AppelService appelService, ExportService exportService) {
        this.appelService = appelService;
        this.exportService = exportService;
    }

    public List<FicheAppelResumeDto> listerHistorique() {
        return appelService.listerHistorique(Session.getUtilisateurConnecte());
    }

    public FicheAppelDto consulterFiche(Integer idFiche) {
        return appelService.consulterFiche(idFiche, Session.getUtilisateurConnecte());
    }

    public File exporterPdf(Integer idFiche, File destination) {
        return exportService.exporterEnPdf(idFiche, Session.getUtilisateurConnecte(), destination);
    }

    public File exporterExcel(Integer idFiche, File destination) {
        return exportService.exporterEnExcel(idFiche, Session.getUtilisateurConnecte(), destination);
    }
}
