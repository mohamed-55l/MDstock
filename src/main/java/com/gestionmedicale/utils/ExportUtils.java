package com.gestionmedicale.utils;

import com.gestionmedicale.model.Accessoire;
import com.gestionmedicale.model.EntreeStock;
import com.gestionmedicale.model.SortieStock;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utilitaire d'export en PDF (iText) et Excel (Apache POI).
 */
public class ExportUtils {

    private ExportUtils() {}

    // ===================== EXPORT PDF =====================

    /** Exporte l'inventaire complet des accessoires en PDF */
    public static void exportInventairePDF(List<Accessoire> accessoires, String filePath,
                                            String nomEtablissement) throws Exception {
        Document doc = new Document(PageSize.A4, 20, 20, 30, 30);
        PdfWriter.getInstance(doc, new FileOutputStream(filePath));
        doc.open();

        // En-tête
        addPDFHeader(doc, "INVENTAIRE DES ACCESSOIRES MÉDICAUX", nomEtablissement);

        // Tableau
        PdfPTable table = new PdfPTable(new float[]{1, 2, 3, 2, 1.5f, 1.5f, 1.5f, 2});
        table.setWidthPercentage(100);
        table.setSpacingBefore(15);

        String[] headers = {"Réf.", "Nom", "Catégorie", "Marque", "Qté", "Qté Min", "Prix Unit.", "Date Exp."};
        addTableHeaders(table, headers);

        for (Accessoire a : accessoires) {
            addTableCell(table, a.getReference(), false);
            addTableCell(table, a.getNom(), false);
            addTableCell(table, a.getCategorieNom() != null ? a.getCategorieNom() : "-", false);
            addTableCell(table, a.getMarque() != null ? a.getMarque() : "-", false);
            addTableCell(table, String.valueOf(a.getQuantiteActuelle()), false);
            addTableCell(table, String.valueOf(a.getQuantiteMinimale()), false);
            addTableCell(table, String.format("%.2f", a.getPrixUnitaire()), false);
            addTableCell(table, a.getDateExpiration() != null ? DateUtils.formatDate(a.getDateExpiration()) : "-", false);
        }

        doc.add(table);
        addPDFFooter(doc, accessoires.size() + " article(s)");
        doc.close();
    }

    /** Exporte l'historique des entrées en PDF */
    public static void exportEntreesPDF(List<EntreeStock> entrees, String filePath,
                                         String nomEtablissement) throws Exception {
        Document doc = new Document(PageSize.A4, 20, 20, 30, 30);
        PdfWriter.getInstance(doc, new FileOutputStream(filePath));
        doc.open();

        addPDFHeader(doc, "HISTORIQUE DES ENTRÉES DE STOCK", nomEtablissement);

        PdfPTable table = new PdfPTable(new float[]{1, 2.5f, 2, 2, 1.5f, 1.5f, 3});
        table.setWidthPercentage(100);
        table.setSpacingBefore(15);

        String[] headers = {"ID", "Accessoire", "Fournisseur", "Date", "Quantité", "Prix", "Observation"};
        addTableHeaders(table, headers);

        for (EntreeStock e : entrees) {
            addTableCell(table, String.valueOf(e.getId()), false);
            addTableCell(table, e.getAccessoireNom(), false);
            addTableCell(table, e.getFournisseurNom() != null ? e.getFournisseurNom() : "-", false);
            addTableCell(table, DateUtils.formatDateSQLite(e.getDateEntree()), false);
            addTableCell(table, String.valueOf(e.getQuantite()), false);
            addTableCell(table, String.format("%.2f", e.getPrix()), false);
            addTableCell(table, e.getObservation() != null ? e.getObservation() : "-", false);
        }

        doc.add(table);
        addPDFFooter(doc, entrees.size() + " entrée(s)");
        doc.close();
    }

    /** Exporte l'historique des sorties en PDF */
    public static void exportSortiesPDF(List<SortieStock> sorties, String filePath,
                                         String nomEtablissement) throws Exception {
        Document doc = new Document(PageSize.A4, 20, 20, 30, 30);
        PdfWriter.getInstance(doc, new FileOutputStream(filePath));
        doc.open();

        addPDFHeader(doc, "HISTORIQUE DES SORTIES DE STOCK", nomEtablissement);

        PdfPTable table = new PdfPTable(new float[]{1, 2.5f, 2, 2, 1.5f, 3, 2});
        table.setWidthPercentage(100);
        table.setSpacingBefore(15);

        String[] headers = {"ID", "Accessoire", "Service", "Date", "Quantité", "Motif", "Utilisateur"};
        addTableHeaders(table, headers);

        for (SortieStock s : sorties) {
            addTableCell(table, String.valueOf(s.getId()), false);
            addTableCell(table, s.getAccessoireNom(), false);
            addTableCell(table, s.getServiceNom() != null ? s.getServiceNom() : "-", false);
            addTableCell(table, DateUtils.formatDateSQLite(s.getDateSortie()), false);
            addTableCell(table, String.valueOf(s.getQuantite()), false);
            addTableCell(table, s.getMotif() != null ? s.getMotif() : "-", false);
            addTableCell(table, s.getUtilisateurNom() != null ? s.getUtilisateurNom() : "-", false);
        }

        doc.add(table);
        addPDFFooter(doc, sorties.size() + " sortie(s)");
        doc.close();
    }

    // ===================== EXPORT EXCEL =====================

    /** Exporte l'inventaire en Excel */
    public static void exportInventaireExcel(List<Accessoire> accessoires, String filePath) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Inventaire");
            CellStyle headerStyle = createExcelHeaderStyle(wb);
            CellStyle dataStyle = createExcelDataStyle(wb);

            String[] headers = {"ID", "Référence", "Nom", "Catégorie", "Marque",
                                 "Qté Actuelle", "Qté Minimale", "Prix Unitaire", "Date Expiration", "Emplacement"};
            createExcelHeaders(sheet, headers, headerStyle);

            int row = 1;
            for (Accessoire a : accessoires) {
                Row r = sheet.createRow(row++);
                createCell(r, 0, String.valueOf(a.getId()), dataStyle);
                createCell(r, 1, a.getReference(), dataStyle);
                createCell(r, 2, a.getNom(), dataStyle);
                createCell(r, 3, a.getCategorieNom() != null ? a.getCategorieNom() : "", dataStyle);
                createCell(r, 4, a.getMarque() != null ? a.getMarque() : "", dataStyle);
                createCell(r, 5, String.valueOf(a.getQuantiteActuelle()), dataStyle);
                createCell(r, 6, String.valueOf(a.getQuantiteMinimale()), dataStyle);
                createCell(r, 7, String.format("%.2f", a.getPrixUnitaire()), dataStyle);
                createCell(r, 8, a.getDateExpiration() != null ? DateUtils.formatDate(a.getDateExpiration()) : "", dataStyle);
                createCell(r, 9, a.getEmplacement() != null ? a.getEmplacement() : "", dataStyle);
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                wb.write(fos);
            }
        }
    }

    /** Exporte les entrées de stock en Excel */
    public static void exportEntreesExcel(List<EntreeStock> entrees, String filePath) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Entrées Stock");
            CellStyle headerStyle = createExcelHeaderStyle(wb);
            CellStyle dataStyle = createExcelDataStyle(wb);

            String[] headers = {"ID", "Accessoire", "Référence", "Fournisseur", "Quantité", "Prix", "Date", "Observation"};
            createExcelHeaders(sheet, headers, headerStyle);

            int row = 1;
            for (EntreeStock e : entrees) {
                Row r = sheet.createRow(row++);
                createCell(r, 0, String.valueOf(e.getId()), dataStyle);
                createCell(r, 1, e.getAccessoireNom(), dataStyle);
                createCell(r, 2, e.getAccessoireRef() != null ? e.getAccessoireRef() : "", dataStyle);
                createCell(r, 3, e.getFournisseurNom() != null ? e.getFournisseurNom() : "", dataStyle);
                createCell(r, 4, String.valueOf(e.getQuantite()), dataStyle);
                createCell(r, 5, String.format("%.2f", e.getPrix()), dataStyle);
                createCell(r, 6, DateUtils.formatDateSQLite(e.getDateEntree()), dataStyle);
                createCell(r, 7, e.getObservation() != null ? e.getObservation() : "", dataStyle);
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                wb.write(fos);
            }
        }
    }

    /** Exporte les sorties de stock en Excel */
    public static void exportSortiesExcel(List<SortieStock> sorties, String filePath) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Sorties Stock");
            CellStyle headerStyle = createExcelHeaderStyle(wb);
            CellStyle dataStyle = createExcelDataStyle(wb);

            String[] headers = {"ID", "Accessoire", "Référence", "Service", "Quantité", "Date", "Motif", "Utilisateur"};
            createExcelHeaders(sheet, headers, headerStyle);

            int row = 1;
            for (SortieStock s : sorties) {
                Row r = sheet.createRow(row++);
                createCell(r, 0, String.valueOf(s.getId()), dataStyle);
                createCell(r, 1, s.getAccessoireNom(), dataStyle);
                createCell(r, 2, s.getAccessoireRef() != null ? s.getAccessoireRef() : "", dataStyle);
                createCell(r, 3, s.getServiceNom() != null ? s.getServiceNom() : "", dataStyle);
                createCell(r, 4, String.valueOf(s.getQuantite()), dataStyle);
                createCell(r, 5, DateUtils.formatDateSQLite(s.getDateSortie()), dataStyle);
                createCell(r, 6, s.getMotif() != null ? s.getMotif() : "", dataStyle);
                createCell(r, 7, s.getUtilisateurNom() != null ? s.getUtilisateurNom() : "", dataStyle);
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                wb.write(fos);
            }
        }
    }

    // ===================== HELPERS PDF =====================

    // ===================== PDF COLOR & FONT SYSTEM =====================

    // Couleurs
    private static final BaseColor COLOR_NAVY      = new BaseColor(15, 23, 42);    // #0f172a
    private static final BaseColor COLOR_TEAL      = new BaseColor(20, 184, 166);  // #14b8a6
    private static final BaseColor COLOR_HEADER_BG = new BaseColor(30, 41, 59);    // #1e293b
    private static final BaseColor COLOR_ROW_LIGHT = new BaseColor(248, 250, 252); // #f8fafc
    private static final BaseColor COLOR_ROW_ALT2  = new BaseColor(241, 245, 249); // #f1f5f9
    private static final BaseColor COLOR_BORDER    = new BaseColor(203, 213, 225); // #cbd5e1
    private static final BaseColor COLOR_TEXT      = new BaseColor(15, 23, 42);    // #0f172a
    private static final BaseColor COLOR_MUTED     = new BaseColor(100, 116, 139); // #64748b

    // Polices
    private static final com.itextpdf.text.Font FONT_ORG =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
            com.itextpdf.text.Font.NORMAL, new BaseColor(148, 163, 184));
    private static final com.itextpdf.text.Font FONT_TITLE =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 17,
            com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
    private static final com.itextpdf.text.Font FONT_SUBTITLE =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8,
            com.itextpdf.text.Font.ITALIC, new BaseColor(148, 163, 184));
    private static final com.itextpdf.text.Font FONT_HEADER =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8,
            com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
    private static final com.itextpdf.text.Font FONT_BODY =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8,
            com.itextpdf.text.Font.NORMAL, COLOR_TEXT);
    private static final com.itextpdf.text.Font FONT_BODY_MUTED =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7,
            com.itextpdf.text.Font.ITALIC, COLOR_MUTED);
    private static final com.itextpdf.text.Font FONT_FOOTER =
        new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8,
            com.itextpdf.text.Font.ITALIC, COLOR_MUTED);

    private static void addPDFHeader(Document doc, String titre, String etablissement) throws DocumentException {
        // Bannière principale sombre
        PdfPTable banner = new PdfPTable(1);
        banner.setWidthPercentage(100);
        banner.setSpacingAfter(0);

        PdfPCell bgCell = new PdfPCell();
        bgCell.setBackgroundColor(COLOR_NAVY);
        bgCell.setPadding(18);
        bgCell.setBorder(Rectangle.NO_BORDER);

        Paragraph title = new Paragraph();
        title.add(new Chunk(etablissement.toUpperCase() + "\n", FONT_ORG));
        title.add(new Chunk(titre, FONT_TITLE));
        title.add(new Chunk("\n" + "Généré le : " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")),
            FONT_SUBTITLE));
        title.setLeading(0, 1.4f);
        bgCell.addElement(title);
        banner.addCell(bgCell);
        doc.add(banner);

        // Barre accent Teal
        PdfPTable accent = new PdfPTable(1);
        accent.setWidthPercentage(100);
        accent.setSpacingAfter(12);
        PdfPCell accentCell = new PdfPCell(new Phrase(" "));
        accentCell.setBackgroundColor(COLOR_TEAL);
        accentCell.setFixedHeight(4);
        accentCell.setBorder(Rectangle.NO_BORDER);
        accent.addCell(accentCell);
        doc.add(accent);
    }

    private static void addTableHeaders(PdfPTable table, String[] headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, FONT_HEADER));
            cell.setBackgroundColor(COLOR_HEADER_BG);
            cell.setPadding(8);
            cell.setBorderColor(COLOR_TEAL);
            cell.setBorderWidth(0.5f);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }
    }

    private static int pdfRowCounter = 0;

    private static void addTableCell(PdfPTable table, String value, boolean unused) {
        boolean alt = (pdfRowCounter / table.getNumberOfColumns()) % 2 == 1;
        PdfPCell cell = new PdfPCell(new Phrase(value != null ? value : "-", FONT_BODY));
        cell.setPadding(6);
        cell.setBorderColor(COLOR_BORDER);
        cell.setBorderWidth(0.4f);
        cell.setBackgroundColor(alt ? COLOR_ROW_ALT2 : COLOR_ROW_LIGHT);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
        pdfRowCounter++;
    }

    private static void addPDFFooter(Document doc, String info) throws DocumentException {
        pdfRowCounter = 0; // reset pour prochaine utilisation

        // Séparateur Teal
        PdfPTable sep = new PdfPTable(1);
        sep.setWidthPercentage(100);
        sep.setSpacingBefore(14);
        PdfPCell sepCell = new PdfPCell(new Phrase(" "));
        sepCell.setBackgroundColor(COLOR_TEAL);
        sepCell.setFixedHeight(2);
        sepCell.setBorder(Rectangle.NO_BORDER);
        sep.addCell(sepCell);
        doc.add(sep);

        // Pied de page
        PdfPTable footer = new PdfPTable(2);
        footer.setWidthPercentage(100);
        footer.setWidths(new float[]{3, 1});

        PdfPCell leftCell = new PdfPCell(new Phrase(
            info + "  |  MDstock — Gestion des Accessoires Médicaux", FONT_FOOTER));
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        PdfPCell rightCell = new PdfPCell(new Phrase(
            "CONFIDENTIEL", new com.itextpdf.text.Font(
                com.itextpdf.text.Font.FontFamily.HELVETICA, 7,
                com.itextpdf.text.Font.BOLD, COLOR_TEAL)));
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        footer.addCell(leftCell);
        footer.addCell(rightCell);
        doc.add(footer);
    }

    // ===================== HELPERS EXCEL =====================

    private static CellStyle createExcelHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createExcelDataStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        return style;
    }

    private static void createExcelHeaders(Sheet sheet, String[] headers, CellStyle style) {
        Row row = sheet.createRow(0);
        row.setHeight((short) 500);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private static void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
