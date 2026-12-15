package ci.esatic.presentic.parametre.controller;

import ci.esatic.presentic.parametre.dto.ParametreDto;
import ci.esatic.presentic.parametre.service.ParametreService;

/**
 * Contrôleur Java pur (zéro @FXML) pour le paramétrage de l'établissement.
 */
public class ParametreController {
    private final ParametreService parametreService;

    public ParametreController(ParametreService parametreService) {
        this.parametreService = parametreService;
    }

    public ParametreDto chargerParametres() {
        return parametreService.chargerParametres();
    }

    public ParametreDto enregistrer(ParametreDto dto) {
        return parametreService.enregistrer(dto);
    }

    public ParametreDto reinitialiserParDefaut() {
        return parametreService.reinitialiserParDefaut();
    }
}
