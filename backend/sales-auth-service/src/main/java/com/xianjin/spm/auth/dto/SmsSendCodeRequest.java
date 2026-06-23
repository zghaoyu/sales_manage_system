package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 发送短信验证码请求。
 *
 * @param mobile 手机号
 * @param scene 验证码场景，如 LOGIN
 */
@Schema(description = "发送短信验证码请求")
public record SmsSendCodeRequest(
        @Schema(description = "手机号", example = "13800000006")
        @NotBlank String mobile,
        @Schema(description = "验证码场景", example = "LOGIN")
        @NotBlank String scene
) {
}
