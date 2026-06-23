package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "SFA token 换取本系统登录态请求")
public record SfaTokenExchangeRequest(
        @Schema(description = "SFA 入口 token。mock 模式仅接受 mock-sfa:{employeeNo}", example = "mock-sfa:SD001")
        @NotBlank String sfaToken,
        @Schema(description = "登录设备类型", example = "MOBILE")
        String deviceType) {
}
