package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "SFA 拜访记录同步请求")
public record SfaVisitSyncRequest(
        @NotBlank String visitNo,
        @NotNull Long customerId,
        @NotNull Long userId,
        Long divisionId,
        Long officeId,
        @NotNull LocalDateTime visitTime,
        Integer visitType,
        String visitContent,
        String visitResult,
        String nextAction,
        String location) {
}
