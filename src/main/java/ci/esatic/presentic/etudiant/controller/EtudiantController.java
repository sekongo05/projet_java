package ci.esatic.presentic.etudiant.controller;

import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.etudiant.dto.EtudiantDto;
import ci.esatic.presentic.classe.service.ClasseService;
import ci.esatic.presentic.etudiant.service.EtudiantService;

import java.util.List;

/**
 * Contrôleur Java pur pour la gestion des étudiants et leur affectation à une classe.
 */
public class EtudiantController {
    private final EtudiantService etudiantService;
    private final ClasseService classeService;

    public EtudiantController(EtudiantService etudiantService, ClasseService classeService) {
        this.etudiantService = etudiantService;
        this.classeService = classeService;
    }

    public List<EtudiantDto> listerEtudiants() {
        return etudiantService.listerTout();
    }

    public List<EtudiantDto> listerEtudiantsParClasse(Integer idClasse) {
        return etudiantService.listerParClasse(idClasse);
    }

    public List<ClasseDto> listerClasses() {
        return classeService.listerTout();
    }

    public EtudiantDto creerEtudiant(String matricule, String nom, String prenom, Integer idClasse) {
        EtudiantDto dto = new EtudiantDto(null, matricule, nom, prenom, idClasse, null, null);
        return etudiantService.creer(dto);
    }

    public EtudiantDto modifierEtudiant(Integer id, String matricule, String nom,
                                        String prenom, Integer idClasse) {
        EtudiantDto dto = new EtudiantDto(id, matricule, nom, prenom, idClasse, null, null);
        return etudiantService.modifier(dto);
    }

    public void affecterClasse(Integer idEtudiant, Integer idClasse) {
        etudiantService.affecterClasse(idEtudiant, idClasse);
    }

    public void supprimerEtudiant(Integer id) {
        etudiantService.supprimer(id);
    }
}
