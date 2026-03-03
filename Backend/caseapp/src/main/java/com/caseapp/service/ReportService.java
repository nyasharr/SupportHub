package com.caseapp.service;

import com.caseapp.dto.ReportCaseRowDTO;
import com.caseapp.dto.ReportDTO;
import com.caseapp.entity.enums.CaseStatus;
import com.caseapp.repository.CaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final CaseRepository caseRepository;

    public ReportDTO buildWeeklyReport() {
        LocalDate today = LocalDate.now();
        LocalDate end = today;
        LocalDate start = end.minusDays(6);
        String periodLabel = String.format(
                "Week: %s \u2013 %s",
                start,
                end
        );
        String title = "Weekly Case Report";
        return buildReport(title, periodLabel, start, end);
    }

    public ReportDTO buildMonthlyReport() {
        LocalDate today = LocalDate.now();
        YearMonth ym = YearMonth.from(today);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        String periodLabel = String.format("Month: %s %d", ym.getMonth(), ym.getYear());
        String title = "Monthly Case Report";
        return buildReport(title, periodLabel, start, end);
    }

    private ReportDTO buildReport(String title, String periodLabel, LocalDate start, LocalDate end) {
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(23, 59, 59);

        long openingBalance = caseRepository.countByCreatedAtBeforeAndStatusNot(startDateTime, CaseStatus.RESOLVED);
        long newCases = caseRepository.countByCreatedAtBetween(startDateTime, endDateTime);
        long closedCases = caseRepository.countByStatusAndLastUpdatedAtBetween(
                CaseStatus.RESOLVED, startDateTime, endDateTime);
        long closingBalance = caseRepository.countByStatusNot(CaseStatus.RESOLVED);

        List<ReportCaseRowDTO> rows = caseRepository.findCaseRowsForPeriod(startDateTime, endDateTime);

        return ReportDTO.builder()
                .title(title)
                .periodLabel(periodLabel)
                .periodStart(start)
                .periodEnd(end)
                .openingBalance(openingBalance)
                .newCases(newCases)
                .closedCases(closedCases)
                .closingBalance(closingBalance)
                .caseRows(rows)
                .generatedAt(LocalDateTime.now())
                .build();
    }
}

