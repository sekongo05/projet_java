package ci.esatic.presentic.export;

import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.appel.entity.LignePresence;
import ci.esatic.presentic.config.AppConfig;
import ci.esatic.presentic.enums.StatutPresence;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de génération réelle des exports PDF (OpenPDF) et Excel (Apache POI).
 */
class ExportServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void exportPdfEtExcelGenereDesFichiersValides() throws Exception {
        AppConfig appConfig = new AppConfig();
        FicheAppel fiche = new FicheAppel(
                42,
                LocalDateTime.of(2026, 12, 14, 10, 30),
                1,
                1,
                1,
                "Yao KOUASSI",
                "Licence 3 DASI",
                "Programmation Orientée Objet Java",
                false
        );
        fiche.ajouterLigne(new LignePresence(1, 42, "ETU-001", "DIALLO", "Aminata", StatutPresence.PRESENT, false));
        fiche.ajouterLigne(new LignePresence(2, 42, "ETU-002", "KONE", "Ibrahim", StatutPresence.ABSENT, false));

        File pdfFile = tempDir.resolve("fiche-test.pdf").toFile();
        ExportateurPDF exportPdf = new ExportateurPDF(appConfig);
        exportPdf.exporter(fiche, pdfFile);
        assertTrue(pdfFile.exists());
        assertTrue(pdfFile.length() > 500);

        File xlsxFile = tempDir.resolve("fiche-test.xlsx").toFile();
        ExportateurExcel exportExcel = new ExportateurExcel(appConfig);
        exportExcel.exporter(fiche, xlsxFile);
        assertTrue(xlsxFile.exists());
        assertTrue(xlsxFile.length() > 1000);

        try (FileInputStream fis = new FileInputStream(xlsxFile);
             Workbook wb = new XSSFWorkbook(fis)) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Fiche de présence", wb.getSheetAt(0).getSheetName());
        }
    }
}
