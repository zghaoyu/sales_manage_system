package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Schema(description = "SFA 客户/门店同步请求")
public record SfaCustomerSyncRequest(
        @NotBlank String customerCode,
        @NotBlank String customerName,
        Integer customerType,
        Long divisionId,
        Long officeId,
        Long ownerUserId,
        String city,
        String district,
        String address,
        BigDecimal monthlySalesEstimate,
        Integer cooperationStatus) {
}
