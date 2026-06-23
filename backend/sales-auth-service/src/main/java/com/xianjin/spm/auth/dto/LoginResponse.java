package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录成功响应。
 *
 * @param accessToken 访问令牌，用于访问受保护接口
 * @param refreshToken 刷新令牌，用于换取新登录态
 * @param expireSeconds accessToken 有效期，单位秒
 * @param currentUser 当前登录用户摘要
 */
@Schema(description = "登录成功响应")
public record LoginResponse(
        @Schema(description = "JWT 访问令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,
        @Schema(description = "JWT 刷新令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String refreshToken,
        @Schema(description = "accessToken 有效期，单位秒", example = "7200")
        long expireSeconds,
        @Schema(description = "当前登录用户摘要")
        UserSummary currentUser
) {
}
