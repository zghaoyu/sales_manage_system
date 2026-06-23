package com.xianjin.spm.process.dto;

import java.time.LocalDate;

public record WorkResultSaveRequest(
        Long id,
        String resultNo,
        Long planId,
        Long userId,
        String employeeNo,
        Long divisionId,
        Long officeId,
        LocalDate resultDate,
        String actualContent,
        Integer completionStatus,
        Integer auditStatus
) {}
