package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "SFA 客户/门店响应")
public record SfaCustomerResponse(
        Long id,
        String customerCode,
        String customerName,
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
