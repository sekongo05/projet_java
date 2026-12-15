package ci.esatic.presentic.appel.controller;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.LigneAppelDto;
import ci.esatic.presentic.appel.service.AppelService;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.util.Session;

import java.util.List;


public class AppelController {
    private final AppelService appelService;
    private final AppConfig appConfig;

    public AppelController(AppelService appelService, AppConfig appConfig) {
        this.appelService = appelService;
        this.appConfig = appConfig;
    }

    public List<String> listerCreneaux() {
        return appConfig.getListeCreneaux();
    }

    public List<AffectationDto> listerMesAffectations() {
        return appelService.listerAffectations(Session.getUtilisateurConnecte());
    }

    public List<LigneAppelDto> listerEtudiants(Integer idAffectation) {
        return appelService.listerEtudiantsPourAppel(idAffectation, Session.getUtilisateurConnecte());
    }

    public FicheAppelDto validerAppel(Integer idAffectation, List<Integer> idsPresents, String creneauHoraire) {
        return appelService.enregistrerAppel(
                idAffectation,
                idsPresents,
                creneauHoraire,
                Session.getUtilisateurConnecte()
        );
    }
}
