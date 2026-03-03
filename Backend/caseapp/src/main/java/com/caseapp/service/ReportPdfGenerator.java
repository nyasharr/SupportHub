package com.caseapp.service;

import com.caseapp.dto.ReportDTO;
import com.caseapp.dto.ReportCaseRowDTO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class ReportPdfGenerator {

    public byte[] generate(ReportDTO dto) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 36, 36, 54, 54);
            PdfWriter.getInstance(document, out);

            document.open();

            addLogo(document);
            addTitleAndPeriod(document, dto);
            addSummarySection(document, dto);
            addCaseTable(document, dto);
            addTimestamp(document, dto);

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate PDF report", ex);
        }
    }

    private void addLogo(Document document) throws IOException, BadElementException {
        ClassPathResource logoResource = new ClassPathResource("static/logo.png");
        if (logoResource.exists()) {
            try (InputStream is = logoResource.getInputStream()) {
                Image logo = Image.getInstance(is.readAllBytes());
                logo.scaleToFit(120, 40);
                logo.setAlignment(Image.ALIGN_LEFT);
                document.add(logo);
            }
        }
    }

    private void addTitleAndPeriod(Document document, ReportDTO dto) throws DocumentException {
        Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font periodFont = new Font(Font.HELVETICA, 11, Font.NORMAL);

        Paragraph title = new Paragraph(dto.getTitle(), titleFont);
        title.setSpacingBefore(10);
        title.setSpacingAfter(4);
        document.add(title);

        Paragraph period = new Paragraph(dto.getPeriodLabel(), periodFont);
        period.setSpacingAfter(10);
        document.add(period);
    }

    private void addSummarySection(Document document, ReportDTO dto) throws DocumentException {
        Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font valueFont = new Font(Font.HELVETICA, 12, Font.NORMAL);

        Paragraph header = new Paragraph("Summary", headerFont);
        header.setSpacingBefore(10);
        header.setSpacingAfter(6);
        document.add(header);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);

        addSummaryRow(table, "Opening Balance", String.valueOf(dto.getOpeningBalance()), valueFont);
        addSummaryRow(table, "New Cases", String.valueOf(dto.getNewCases()), valueFont);
        addSummaryRow(table, "Closed Cases", String.valueOf(dto.getClosedCases()), valueFont);
        addSummaryRow(table, "Closing Balance", String.valueOf(dto.getClosingBalance()), valueFont);

        document.add(table);
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font valueFont) {
        Font labelFont = new Font(Font.HELVETICA, 11, Font.BOLD);
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorderWidth(0.5f);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorderWidth(0.5f);
        table.addCell(valueCell);
    }

    private void addCaseTable(Document document, ReportDTO dto) throws DocumentException {
        Font headerFont = new Font(Font.HELVETICA, 11, Font.BOLD);
        Font cellFont = new Font(Font.HELVETICA, 10, Font.NORMAL);

        Paragraph header = new Paragraph("Detailed Cases", headerFont);
        header.setSpacingBefore(15);
        header.setSpacingAfter(6);
        document.add(header);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2.5f, 1.5f, 2.0f, 3.0f, 2.0f});

        addHeaderCell(table, "WORKSTREAM", headerFont);
        addHeaderCell(table, "STATUS", headerFont);
        addHeaderCell(table, "TIMELINE", headerFont);
        addHeaderCell(table, "COMMENTS", headerFont);
        addHeaderCell(table, "KEY RESOURCE", headerFont);

        for (ReportCaseRowDTO row : dto.getCaseRows()) {
            table.addCell(new PdfPCell(new Phrase(row.getWorkstream(), cellFont)));
            table.addCell(new PdfPCell(new Phrase(
                    row.getStatus() != null ? row.getStatus().name() : "", cellFont)));
            table.addCell(new PdfPCell(new Phrase(row.getTimeline(), cellFont)));
            table.addCell(new PdfPCell(new Phrase(row.getComments(), cellFont)));
            table.addCell(new PdfPCell(new Phrase(row.getKeyResource(), cellFont)));
        }

        document.add(table);
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(Color.LIGHT_GRAY);
        cell.setBorderWidth(0.75f);
        table.addCell(cell);
    }

    private void addTimestamp(Document document, ReportDTO dto) throws DocumentException {
        Font tsFont = new Font(Font.HELVETICA, 9, Font.ITALIC);
        Paragraph ts = new Paragraph(
                "Generated at: " + dto.getGeneratedAt(),
                tsFont
        );
        ts.setSpacingBefore(15);
        document.add(ts);
    }
}

