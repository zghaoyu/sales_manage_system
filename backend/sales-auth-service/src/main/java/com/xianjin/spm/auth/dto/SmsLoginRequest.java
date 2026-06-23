package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 手机号验证码登录请求。
 *
 * @param mobile 手机号
 * @param code 验证码
 * @param deviceType 登录设备类型，如 PC、MOBILE
 */
@Schema(description = "手机号验证码登录请求")
public record SmsLoginRequest(
        @Schema(description = "手机号", example = "13800000006")
        @NotBlank String mobile,
        @Schema(description = "验证码", example = "123456")
        @NotBlank String code,
        @Schema(description = "登录设备类型", example = "MOBILE")
        String deviceType
) {
}
