package ci.esatic.presentic.export;

import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.appel.entity.LignePresence;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Images;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Implémentation Apache POI pour l'export d'une fiche de présence au format Excel (.xlsx).
 */
public class ExportateurExcel implements ExportateurFiche {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppConfig appConfig;

    public ExportateurExcel(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Override
    public void exporter(FicheAppel fiche, File fichier) {
        if (fiche == null || fichier == null) {
            throw new MetierException("Fiche ou fichier cible manquant pour l'export Excel.");
        }
        File parent = fichier.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(fichier)) {
            Sheet sheet = workbook.createSheet("Fiche de présence");

            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            CellStyle boldStyle = workbook.createCellStyle();
            boldStyle.setFont(boldFont);

            int rowIdx = ajouterEntete(workbook, sheet, titleStyle, boldStyle);

            rowIdx = ajouterMeta(sheet, rowIdx, "Date et heure :", FORMATTER.format(fiche.getDateHeure()), boldStyle);
            if (fiche.getCreneauHoraire() != null && !fiche.getCreneauHoraire().isBlank()) {
                rowIdx = ajouterMeta(sheet, rowIdx, "Séance :", fiche.getCreneauHoraire(), boldStyle);
            }
            rowIdx = ajouterMeta(sheet, rowIdx, "Classe :", fiche.getClasseLibelle(), boldStyle);
            rowIdx = ajouterMeta(sheet, rowIdx, "Matière :", fiche.getMatiereLibelle(), boldStyle);
            rowIdx = ajouterMeta(sheet, rowIdx, "Enseignant :", fiche.getEnseignantNomComplet(), boldStyle);
            rowIdx++;

            Row headerRow = sheet.createRow(rowIdx++);
            String[] cols = {"Matricule", "Nom", "Prénom", "Statut"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }

            for (LignePresence ligne : fiche.getLignes()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(ligne.getMatricule());
                row.createCell(1).setCellValue(ligne.getNom());
                row.createCell(2).setCellValue(ligne.getPrenom());
                row.createCell(3).setCellValue(ligne.getStatut().name());
            }

            rowIdx++;
            Row totalRow = sheet.createRow(rowIdx);
            Cell totalLabel = totalRow.createCell(0);
            totalLabel.setCellValue("Synthèse");
            totalLabel.setCellStyle(boldStyle);
            totalRow.createCell(1).setCellValue("Total : " + fiche.getLignes().size());
            totalRow.createCell(2).setCellValue("Présents : " + fiche.getNombrePresents());
            totalRow.createCell(3).setCellValue("Absents : " + fiche.getNombreAbsents());

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(fos);
        } catch (IOException e) {
            throw new MetierException("Erreur lors de la génération du fichier Excel : " + e.getMessage());
        }
    }

    private int ajouterEntete(Workbook workbook, Sheet sheet, CellStyle titleStyle, CellStyle boldStyle)
            throws IOException {
        String logoPath = appConfig.getEcoleLogo();
        byte[] logoBytes = Images.chargerOctets(logoPath);
        int textCol = logoBytes != null ? 1 : 0;

        Row rEcole = sheet.createRow(0);
        rEcole.setHeightInPoints(24);
        Cell cEcole = rEcole.createCell(textCol);
        cEcole.setCellValue(appConfig.getEcoleNom());
        cEcole.setCellStyle(boldStyle);

        int rowIdx = 1;
        String slogan = appConfig.getEcoleSlogan();
        if (slogan != null && !slogan.isBlank()) {
            Row rSlogan = sheet.createRow(rowIdx++);
            rSlogan.setHeightInPoints(18);
            rSlogan.createCell(textCol).setCellValue(slogan);
        }

        if (logoBytes != null) {
            int pictureType = logoPath.toLowerCase().endsWith(".jpg") || logoPath.toLowerCase().endsWith(".jpeg")
                    ? Workbook.PICTURE_TYPE_JPEG
                    : Workbook.PICTURE_TYPE_PNG;
            int pictureIdx = workbook.addPicture(logoBytes, pictureType);
            Drawing<?> drawing = sheet.createDrawingPatriarch();
            ClientAnchor anchor = workbook.getCreationHelper().createClientAnchor();
            anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);
            anchor.setCol1(0);
            anchor.setRow1(0);
            anchor.setCol2(1);
            anchor.setRow2(Math.max(2, rowIdx));
            drawing.createPicture(anchor, pictureIdx);
        }

        rowIdx++;
        Row rTitre = sheet.createRow(rowIdx++);
        Cell cTitre = rTitre.createCell(0);
        cTitre.setCellValue("FICHE DE PRÉSENCE");
        cTitre.setCellStyle(titleStyle);
        return rowIdx;
    }

    private int ajouterMeta(Sheet sheet, int rowIdx, String label, String value, CellStyle boldStyle) {
        Row row = sheet.createRow(rowIdx);
        Cell c1 = row.createCell(0);
        c1.setCellValue(label);
        c1.setCellStyle(boldStyle);
        row.createCell(1).setCellValue(value == null ? "" : value);
        return rowIdx + 1;
    }
}
