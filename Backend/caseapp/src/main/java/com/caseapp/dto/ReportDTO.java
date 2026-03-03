package com.caseapp.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ReportDTO {

    private String title;

    private String periodLabel;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private long openingBalance;

    private long newCases;

    private long closedCases;

    private long closingBalance;

    private List<ReportCaseRowDTO> caseRows;

    private LocalDateTime generatedAt;
}

