package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "SFA 拜访记录响应")
public record SfaVisitResponse(
        Long id,
        String visitNo,
        Long customerId,
        Long userId,
        Long divisionId,
        Long officeId,
        LocalDateTime visitTime,
        Integer visitType,
        String visitContent,
        String visitResult,
        String nextAction,
        String location,
        Integer visitStatus) {
}
