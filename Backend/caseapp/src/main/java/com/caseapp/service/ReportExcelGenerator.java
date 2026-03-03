package com.caseapp.service;

import com.caseapp.dto.ReportCaseRowDTO;
import com.caseapp.dto.ReportDTO;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class ReportExcelGenerator {

    public byte[] generate(ReportDTO dto) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Report");
            int rowIdx = 0;

            rowIdx = addLogo(workbook, sheet, rowIdx);
            rowIdx = addTitleAndPeriod(workbook, sheet, dto, rowIdx + 1);
            rowIdx = addSummarySection(workbook, sheet, dto, rowIdx + 1);
            rowIdx = addCaseTable(workbook, sheet, dto, rowIdx + 2);
            addTimestamp(workbook, sheet, dto, rowIdx + 2);

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate Excel report", ex);
        }
    }

    private int addLogo(XSSFWorkbook workbook, Sheet sheet, int rowIdx) throws IOException {
        ClassPathResource logoResource = new ClassPathResource("static/logo.png");
        if (!logoResource.exists()) {
            return rowIdx;
        }
        try (InputStream is = logoResource.getInputStream()) {
            byte[] bytes = IOUtils.toByteArray(is);
            int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
            XSSFDrawing drawing = (XSSFDrawing) sheet.createDrawingPatriarch();
            XSSFClientAnchor anchor = new XSSFClientAnchor();
            anchor.setCol1(0);
            anchor.setRow1(rowIdx);
            drawing.createPicture(anchor, pictureIdx);
        }
        return rowIdx + 4;
    }

    private int addTitleAndPeriod(XSSFWorkbook workbook, Sheet sheet, ReportDTO dto, int rowIdx) {
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);

        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(titleFont);

        Row titleRow = sheet.createRow(rowIdx);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(dto.getTitle());
        titleCell.setCellStyle(titleStyle);

        Row periodRow = sheet.createRow(rowIdx + 1);
        periodRow.createCell(0).setCellValue(dto.getPeriodLabel());

        return rowIdx + 2;
    }

    private int addSummarySection(XSSFWorkbook workbook, Sheet sheet, ReportDTO dto, int rowIdx) {
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);

        Row headerRow = sheet.createRow(rowIdx);
        Cell summaryHeader = headerRow.createCell(0);
        summaryHeader.setCellValue("Summary");
        summaryHeader.setCellStyle(headerStyle);

        String[][] rows = new String[][]{
                {"Opening Balance", String.valueOf(dto.getOpeningBalance())},
                {"New Cases", String.valueOf(dto.getNewCases())},
                {"Closed Cases", String.valueOf(dto.getClosedCases())},
                {"Closing Balance", String.valueOf(dto.getClosingBalance())}
        };

        int current = rowIdx + 1;
        for (String[] r : rows) {
            Row row = sheet.createRow(current++);
            row.createCell(0).setCellValue(r[0]);
            row.createCell(1).setCellValue(r[1]);
        }
        return current;
    }

    private int addCaseTable(XSSFWorkbook workbook, Sheet sheet, ReportDTO dto, int rowIdx) {
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);

        Row headerRow = sheet.createRow(rowIdx++);
        String[] headers = new String[]{
                "WORKSTREAM", "STATUS", "TIMELINE", "COMMENTS", "KEY RESOURCE"
        };
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        for (ReportCaseRowDTO rowDto : dto.getCaseRows()) {
            Row row = sheet.createRow(rowIdx++);
            createCell(row, 0, rowDto.getWorkstream(), cellStyle);
            createCell(row, 1, rowDto.getStatus() != null ? rowDto.getStatus().name() : "", cellStyle);
            createCell(row, 2, rowDto.getTimeline(), cellStyle);
            createCell(row, 3, rowDto.getComments(), cellStyle);
            createCell(row, 4, rowDto.getKeyResource(), cellStyle);
        }

        return rowIdx;
    }

    private void createCell(Row row, int idx, String value, CellStyle style) {
        Cell cell = row.createCell(idx);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void addTimestamp(XSSFWorkbook workbook, Sheet sheet, ReportDTO dto, int rowIdx) {
        Font tsFont = workbook.createFont();
        tsFont.setItalic(true);
        CellStyle tsStyle = workbook.createCellStyle();
        tsStyle.setFont(tsFont);

        Row row = sheet.createRow(rowIdx);
        Cell cell = row.createCell(0);
        cell.setCellValue("Generated at: " + dto.getGeneratedAt());
        cell.setCellStyle(tsStyle);
    }
}

