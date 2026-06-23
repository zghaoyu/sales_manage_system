package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 发送短信验证码响应。
 *
 * @param success 是否发送成功
 * @param expireSeconds 验证码有效期，单位秒
 */
@Schema(description = "发送短信验证码响应")
public record SmsSendCodeResponse(
        @Schema(description = "是否发送成功", example = "true")
        boolean success,
        @Schema(description = "验证码有效期，单位秒", example = "300")
        long expireSeconds
) {
}
