package com.caseapp.controller;

import com.caseapp.dto.ReportDTO;
import com.caseapp.service.ReportExcelGenerator;
import com.caseapp.service.ReportPdfGenerator;
import com.caseapp.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ReportPdfGenerator pdfGenerator;
    private final ReportExcelGenerator excelGenerator;

    @GetMapping("/{type}")
    public ResponseEntity<byte[]> generateReport(@PathVariable("type") String type,
                                                 @RequestParam("format") String format,
                                                 Authentication authentication) {
        // Any authenticated user may download reports; Authentication is only used to enforce login.
        ReportDTO dto = switch (type.toLowerCase()) {
            case "weekly" -> reportService.buildWeeklyReport();
            case "monthly" -> reportService.buildMonthlyReport();
            default -> throw new IllegalArgumentException("Unsupported report type: " + type);
        };

        String normalizedFormat = format.toLowerCase();
        byte[] body;
        String filename;
        MediaType mediaType;

        switch (normalizedFormat) {
            case "pdf" -> {
                body = pdfGenerator.generate(dto);
                filename = type.toLowerCase() + "-report.pdf";
                mediaType = MediaType.APPLICATION_PDF;
            }
            case "xlsx" -> {
                body = excelGenerator.generate(dto);
                filename = type.toLowerCase() + "-report.xlsx";
                mediaType = MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            }
            default -> throw new IllegalArgumentException("Unsupported format: " + format);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDispositionFormData("attachment", filename);

        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }
}

