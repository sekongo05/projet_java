package ci.esatic.presentic.affectation.controller;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.affectation.service.AffectationService;

import java.util.List;

/**
 * Contrôleur Java pur pour l'affectation enseignant / matière / classe.
 */
public class AffectationController {
    private final AffectationService affectationService;

    public AffectationController(AffectationService affectationService) {
        this.affectationService = affectationService;
    }

    public List<ClasseDto> listerClasses() {
        return affectationService.listerClasses();
    }

    public List<MatiereDto> listerMatieres() {
        return affectationService.listerMatieres();
    }

    public List<EnseignantDto> listerEnseignantsActifs() {
        return affectationService.listerEnseignantsActifs();
    }

    public List<AffectationDto> listerAffectations() {
        return affectationService.listerTout();
    }

    public AffectationDto affecter(Integer idClasse, Integer idMatiere, Integer idEnseignant) {
        return affectationService.affecterEnseignant(idClasse, idMatiere, idEnseignant);
    }

    public void supprimerAffectation(Integer idAffectation) {
        affectationService.supprimer(idAffectation);
    }
}
