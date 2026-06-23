package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 刷新登录态请求。
 *
 * @param refreshToken 登录时返回的刷新令牌
 */
@Schema(description = "刷新登录态请求")
public record RefreshTokenRequest(
        @Schema(description = "刷新令牌", example = "mock-refresh-6-uuid")
        @NotBlank String refreshToken
) {
}
