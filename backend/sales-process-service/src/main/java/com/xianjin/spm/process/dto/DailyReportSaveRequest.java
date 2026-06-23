package com.xianjin.spm.process.dto;

import java.time.LocalDate;

public record DailyReportSaveRequest(
        Long id,
        String reportNo,
        Long userId,
        String employeeNo,
        Long divisionId,
        Long officeId,
        LocalDate reportDate,
        String workSummary,
        Integer reportStatus
) {}
