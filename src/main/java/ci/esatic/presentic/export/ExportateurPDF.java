package ci.esatic.presentic.export;

import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.appel.entity.LignePresence;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.enums.StatutPresence;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.util.Images;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Implémentation OpenPDF pour l'export d'une fiche de présence au format PDF.
 */
public class ExportateurPDF implements ExportateurFiche {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color BLEU_ESATIC = new Color(27, 54, 93);
    private static final Color FOND_ENTETE = new Color(244, 246, 249);
    private static final Color VERT_PRESENT = new Color(46, 125, 50);
    private static final Color ROUGE_ABSENT = new Color(198, 40, 40);

    private final AppConfig appConfig;

    public ExportateurPDF(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Override
    public void exporter(FicheAppel fiche, File fichier) {
        if (fiche == null || fichier == null) {
            throw new MetierException("Fiche ou fichier cible manquant pour l'export PDF.");
        }
        File parent = fichier.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(fichier)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            ajouterEntete(document);
            ajouterMetadonnees(document, fiche);
            ajouterTableau(document, fiche);
            ajouterSynthese(document, fiche);

            document.close();
        } catch (DocumentException | IOException e) {
            throw new MetierException("Erreur lors de la génération du fichier PDF : " + e.getMessage());
        }
    }

    private void ajouterEntete(Document document) throws DocumentException, IOException {
        Font fontEcole = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, BLEU_ESATIC);
        Font fontSlogan = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.GRAY);
        Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);

        String logoPath = appConfig.getEcoleLogo();
        byte[] logoBytes = Images.chargerOctets(logoPath);
        if (logoBytes != null) {
            Image logo = Image.getInstance(logoBytes);
            logo.scaleToFit(90, 50);
            logo.setAlignment(Element.ALIGN_LEFT);
            logo.setSpacingAfter(4);
            document.add(logo);
        }

        Paragraph pEcole = new Paragraph(appConfig.getEcoleNom(), fontEcole);
        pEcole.setAlignment(Element.ALIGN_LEFT);
        pEcole.setSpacingAfter(2);
        document.add(pEcole);

        String slogan = appConfig.getEcoleSlogan();
        if (slogan != null && !slogan.isBlank()) {
            Paragraph pSlogan = new Paragraph(slogan, fontSlogan);
            pSlogan.setAlignment(Element.ALIGN_LEFT);
            pSlogan.setSpacingAfter(8);
            document.add(pSlogan);
        }

        Paragraph pTitre = new Paragraph("FICHE DE PRÉSENCE", fontTitre);
        pTitre.setAlignment(Element.ALIGN_CENTER);
        pTitre.setSpacingBefore(6);
        pTitre.setSpacingAfter(14);
        document.add(pTitre);
    }

    private void ajouterMetadonnees(Document document, FicheAppel fiche) throws DocumentException {
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
        Font valFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(14);
        infoTable.setWidths(new float[]{1.2f, 3.8f});

        ajouterLigneInfo(infoTable, "Date et heure :", FORMATTER.format(fiche.getDateHeure()), labelFont, valFont);
        if (fiche.getCreneauHoraire() != null && !fiche.getCreneauHoraire().isBlank()) {
            ajouterLigneInfo(infoTable, "Séance :", fiche.getCreneauHoraire(), labelFont, valFont);
        }
        ajouterLigneInfo(infoTable, "Classe :", fiche.getClasseLibelle(), labelFont, valFont);
        ajouterLigneInfo(infoTable, "Matière :", fiche.getMatiereLibelle(), labelFont, valFont);
        ajouterLigneInfo(infoTable, "Enseignant :", fiche.getEnseignantNomComplet(), labelFont, valFont);

        document.add(infoTable);
    }

    private void ajouterLigneInfo(PdfPTable table, String label, String value,
                                  Font labelFont, Font valFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setBackgroundColor(FOND_ENTETE);
        c1.setPadding(6);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value == null ? "" : value, valFont));
        c2.setPadding(6);
        table.addCell(c2);
    }

    private void ajouterTableau(Document document, FicheAppel fiche) throws DocumentException {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.6f, 2.2f, 2.2f, 1.4f});
        table.setSpacingAfter(14);

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        String[] headers = {"Matricule", "Nom", "Prénom", "Statut"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(BLEU_ESATIC);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(7);
            table.addCell(cell);
        }

        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        Font presentFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, VERT_PRESENT);
        Font absentFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ROUGE_ABSENT);

        for (LignePresence ligne : fiche.getLignes()) {
            table.addCell(creerCellule(ligne.getMatricule(), cellFont, Element.ALIGN_LEFT));
            table.addCell(creerCellule(ligne.getNom(), cellFont, Element.ALIGN_LEFT));
            table.addCell(creerCellule(ligne.getPrenom(), cellFont, Element.ALIGN_LEFT));

            boolean estPresent = ligne.getStatut() == StatutPresence.PRESENT;
            table.addCell(creerCellule(
                    ligne.getStatut().name(),
                    estPresent ? presentFont : absentFont,
                    Element.ALIGN_CENTER
            ));
        }

        document.add(table);
    }

    private PdfPCell creerCellule(String texte, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(texte == null ? "" : texte, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(5);
        return cell;
    }

    private void ajouterSynthese(Document document, FicheAppel fiche) throws DocumentException {
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BLEU_ESATIC);
        int total = fiche.getLignes().size();
        Paragraph pTotal = new Paragraph(
                "Effectif total : " + total
                        + "   |   Présents : " + fiche.getNombrePresents()
                        + "   |   Absents : " + fiche.getNombreAbsents(),
                boldFont
        );
        document.add(pTotal);
    }
}
