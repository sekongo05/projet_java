package ci.esatic.presentic.enseignant.controller;

import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.enseignant.service.EnseignantService;

import java.util.List;

/**
 * Contrôleur Java pur pour la gestion des enseignants.
 */
public class EnseignantController {
    private final EnseignantService enseignantService;

    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    public List<EnseignantDto> listerEnseignants() {
        return enseignantService.listerTout();
    }

    public EnseignantDto creerEnseignant(String nom, String prenom, String login,
                                         String motDePasse, String email, String telephone) {
        EnseignantDto dto = new EnseignantDto(null, nom, prenom, login, email, telephone);
        return enseignantService.creer(dto, motDePasse);
    }

    public EnseignantDto modifierEnseignant(Integer id, String nom, String prenom, String login,
                                            String nouveauMotDePasse, String email, String telephone) {
        EnseignantDto dto = new EnseignantDto(id, nom, prenom, login, email, telephone);
        return enseignantService.modifier(dto, nouveauMotDePasse);
    }

    public void supprimerEnseignant(Integer id) {
        enseignantService.supprimer(id);
    }
}
