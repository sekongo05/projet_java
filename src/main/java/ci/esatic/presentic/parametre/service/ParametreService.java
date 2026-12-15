package ci.esatic.presentic.parametre.service;

import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.parametre.dto.ParametreDto;
import ci.esatic.presentic.parametre.repository.ParametreRepository;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles métier pour la gestion et la persistance des paramètres de l'établissement.
 */
public class ParametreService {
    public static final String CLE_ECOLE_SIGLE = "app.ecole.sigle";
    public static final String CLE_ECOLE_NOM = "app.ecole.nom";
    public static final String CLE_ECOLE_SLOGAN = "app.ecole.slogan";
    public static final String CLE_ECOLE_LOGO = "app.ecole.logo";
    public static final String CLE_EXPORT_DIR = "app.export.dir";
    public static final String CLE_SEANCES_CRENEAUX = "app.seances.creneaux";

    private final ParametreRepository parametreRepository;
    private final AppConfig appConfig;

    public ParametreService(ParametreRepository parametreRepository, AppConfig appConfig) {
        this.parametreRepository = parametreRepository;
        this.appConfig = appConfig;
    }

    public ParametreDto chargerParametres() {
        return new ParametreDto(
                appConfig.getEcoleSigle(),
                appConfig.getEcoleNom(),
                appConfig.getEcoleSlogan(),
                appConfig.getEcoleLogo(),
                appConfig.getExportDir(),
                appConfig.getSeancesCreneaux()
        );
    }

    public void chargerEtAppliquerDepuisBase() {
        Map<String, String> valeurs = parametreRepository.chargerTout();
        if (!valeurs.isEmpty()) {
            appConfig.appliquerSurcharges(valeurs);
        }
    }

    public ParametreDto enregistrer(ParametreDto dto) {
        if (dto == null) {
            throw new MetierException("Les paramètres ne peuvent pas être nuls.");
        }
        String sigle = nettoyer(dto.getEcoleSigle());
        String nom = nettoyer(dto.getEcoleNom());
        String slogan = nettoyer(dto.getEcoleSlogan());
        String logo = nettoyer(dto.getEcoleLogo());
        String exportDir = nettoyer(dto.getExportDir());
        String creneaux = nettoyer(dto.getSeancesCreneaux());

        if (sigle.isEmpty()) {
            throw new MetierException("Le sigle de l'établissement est obligatoire.");
        }
        if (nom.isEmpty()) {
            throw new MetierException("Le nom complet de l'établissement est obligatoire.");
        }
        if (exportDir.isEmpty()) {
            throw new MetierException("Le dossier d'export est obligatoire.");
        }
        if (creneaux.isEmpty()) {
            throw new MetierException("Au moins un créneau de séance est obligatoire.");
        }

        Map<String, String> map = new LinkedHashMap<>();
        map.put(CLE_ECOLE_SIGLE, sigle);
        map.put(CLE_ECOLE_NOM, nom);
        map.put(CLE_ECOLE_SLOGAN, slogan);
        map.put(CLE_ECOLE_LOGO, logo);
        map.put(CLE_EXPORT_DIR, exportDir);
        map.put(CLE_SEANCES_CRENEAUX, creneaux);

        parametreRepository.sauvegarderTout(map);
        appConfig.appliquerSurcharges(map);
        return chargerParametres();
    }

    public ParametreDto reinitialiserParDefaut() {
        parametreRepository.supprimerTout();
        appConfig.reinitialiserSurcharges();
        return chargerParametres();
    }

    private String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }
}
