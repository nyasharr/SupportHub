package com.caseapp.dto;

import com.caseapp.entity.enums.CaseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ReportCaseRowDTO {

    private String workstream;

    private CaseStatus status;

    /**
     * Timeline label, e.g. "2026-03-01 → 2026-03-05".
     */
    private String timeline;

    /**
     * Comments or summary notes.
     */
    private String comments;

    /**
     * Key resource / primary contact.
     */
    private String keyResource;
}

