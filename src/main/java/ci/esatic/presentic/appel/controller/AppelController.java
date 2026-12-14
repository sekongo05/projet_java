package ci.esatic.presentic.appel.controller;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.LigneAppelDto;
import ci.esatic.presentic.appel.service.AppelService;
import ci.esatic.presentic.util.Session;

import java.util.List;

/**
 * Contrôleur Java pur (zéro @FXML) pour la réalisation et la validation d'un appel.
 */
public class AppelController {
    private final AppelService appelService;

    public AppelController(AppelService appelService) {
        this.appelService = appelService;
    }

    public List<AffectationDto> listerMesAffectations() {
        return appelService.listerAffectations(Session.getUtilisateurConnecte());
    }

    public List<LigneAppelDto> listerEtudiants(Integer idAffectation) {
        return appelService.listerEtudiantsPourAppel(idAffectation, Session.getUtilisateurConnecte());
    }

    public FicheAppelDto validerAppel(Integer idAffectation, List<Integer> idsPresents) {
        return appelService.enregistrerAppel(
                idAffectation,
                idsPresents,
                Session.getUtilisateurConnecte()
        );
    }
}
