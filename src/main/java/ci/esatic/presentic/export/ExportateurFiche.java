package ci.esatic.presentic.export;

import ci.esatic.presentic.appel.entity.FicheAppel;

import java.io.File;

/**
 * Contrat Strategy pour l'export d'une fiche de présence (PDF ou Excel).
 */
public interface ExportateurFiche {

    void exporter(FicheAppel fiche, File fichier);
}
