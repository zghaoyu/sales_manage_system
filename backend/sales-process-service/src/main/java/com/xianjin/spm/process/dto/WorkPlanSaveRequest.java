package com.xianjin.spm.process.dto;

import java.time.LocalDate;

public record WorkPlanSaveRequest(
        Long id,
        String planNo,
        Long userId,
        String employeeNo,
        Long divisionId,
        Long officeId,
        LocalDate planDate,
        String workType,
        String planContent,
        Integer planStatus
) {}
