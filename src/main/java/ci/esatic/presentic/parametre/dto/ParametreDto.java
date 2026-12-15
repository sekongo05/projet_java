package ci.esatic.presentic.parametre.dto;

/**
 * DTO regroupant les paramètres configurables de l'établissement et des exports.
 */
public class ParametreDto {
    private String ecoleSigle;
    private String ecoleNom;
    private String ecoleSlogan;
    private String ecoleLogo;
    private String exportDir;
    private String seancesCreneaux;

    public ParametreDto() {
    }

    public ParametreDto(String ecoleSigle,
                        String ecoleNom,
                        String ecoleSlogan,
                        String ecoleLogo,
                        String exportDir) {
        this(ecoleSigle, ecoleNom, ecoleSlogan, ecoleLogo, exportDir, null);
    }

    public ParametreDto(String ecoleSigle,
                        String ecoleNom,
                        String ecoleSlogan,
                        String ecoleLogo,
                        String exportDir,
                        String seancesCreneaux) {
        this.ecoleSigle = ecoleSigle;
        this.ecoleNom = ecoleNom;
        this.ecoleSlogan = ecoleSlogan;
        this.ecoleLogo = ecoleLogo;
        this.exportDir = exportDir;
        this.seancesCreneaux = seancesCreneaux;
    }

    public String getEcoleSigle() {
        return ecoleSigle;
    }

    public void setEcoleSigle(String ecoleSigle) {
        this.ecoleSigle = ecoleSigle;
    }

    public String getEcoleNom() {
        return ecoleNom;
    }

    public void setEcoleNom(String ecoleNom) {
        this.ecoleNom = ecoleNom;
    }

    public String getEcoleSlogan() {
        return ecoleSlogan;
    }

    public void setEcoleSlogan(String ecoleSlogan) {
        this.ecoleSlogan = ecoleSlogan;
    }

    public String getEcoleLogo() {
        return ecoleLogo;
    }

    public void setEcoleLogo(String ecoleLogo) {
        this.ecoleLogo = ecoleLogo;
    }

    public String getExportDir() {
        return exportDir;
    }

    public void setExportDir(String exportDir) {
        this.exportDir = exportDir;
    }

    public String getSeancesCreneaux() {
        return seancesCreneaux;
    }

    public void setSeancesCreneaux(String seancesCreneaux) {
        this.seancesCreneaux = seancesCreneaux;
    }
}
