package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "SFA 销量响应")
public record SfaSalesResponse(
        String sourceBizId,
        LocalDate dataDate,
        Long divisionId,
        Long officeId,
        Long userId,
        String productCode,
        BigDecimal salesAmount,
        BigDecimal salesVolume,
        boolean mock,
        String mockReason) {
}
