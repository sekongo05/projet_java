package ci.esatic.presentic.matiere.controller;

import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.matiere.service.MatiereService;

import java.util.List;

/**
 * Contrôleur Java pur pour la gestion des matières.
 */
public class MatiereController {
    private final MatiereService matiereService;

    public MatiereController(MatiereService matiereService) {
        this.matiereService = matiereService;
    }

    public List<MatiereDto> listerMatieres() {
        return matiereService.listerTout();
    }

    public MatiereDto creerMatiere(String code, String libelle) {
        return matiereService.creer(new MatiereDto(null, code, libelle));
    }

    public MatiereDto modifierMatiere(Integer id, String code, String libelle) {
        return matiereService.modifier(new MatiereDto(id, code, libelle));
    }

    public void supprimerMatiere(Integer id) {
        matiereService.supprimer(id);
    }
}
