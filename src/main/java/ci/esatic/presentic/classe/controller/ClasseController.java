package ci.esatic.presentic.classe.controller;

import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.classe.service.ClasseService;

import java.util.List;

/**
 * Contrôleur Java pur pour la gestion des classes.
 */
public class ClasseController {
    private final ClasseService classeService;

    public ClasseController(ClasseService classeService) {
        this.classeService = classeService;
    }

    public List<ClasseDto> listerClasses() {
        return classeService.listerTout();
    }

    public ClasseDto creerClasse(String code, String libelle, String anneeAcademique) {
        return classeService.creer(new ClasseDto(null, code, libelle, anneeAcademique));
    }

    public ClasseDto modifierClasse(Integer id, String code, String libelle, String anneeAcademique) {
        return classeService.modifier(new ClasseDto(id, code, libelle, anneeAcademique));
    }

    public void supprimerClasse(Integer id) {
        classeService.supprimer(id);
    }
}
