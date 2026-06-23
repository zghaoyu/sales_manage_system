package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书登录请求。
 *
 * @param code 飞书授权 code；本地联调支持 emp:/mobile:/fs:/open:/union: 前缀模拟飞书身份
 * @param deviceType 登录设备类型，如 PC、MOBILE
 * @param employeeNo 飞书/HR 返回的员工号，本地联调可直接传入
 * @param mobile 飞书返回的手机号，本地联调可直接传入
 * @param feishuUserId 飞书 user_id
 * @param feishuOpenId 飞书 open_id
 * @param feishuUnionId 飞书 union_id
 */
@Schema(description = "飞书登录请求")
public record FeishuLoginRequest(
        @Schema(description = "飞书授权 code", example = "emp:SD001")
        @NotBlank String code,
        @Schema(description = "登录设备类型", example = "PC")
        String deviceType,
        @Schema(description = "员工号", example = "SD001")
        String employeeNo,
        @Schema(description = "手机号", example = "13800000006")
        String mobile,
        @Schema(description = "飞书 user_id", example = "ou_xxx")
        String feishuUserId,
        @Schema(description = "飞书 open_id", example = "ou_open_xxx")
        String feishuOpenId,
        @Schema(description = "飞书 union_id", example = "on_union_xxx")
        String feishuUnionId
) {
}
