package com.xianjin.spm.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 当前用户权限摘要。
 *
 * @param roleList 角色编码列表，如 ROLE_SALES_DIRECTOR
 * @param menuCodes 可访问菜单编码
 * @param buttonCodes 可访问按钮编码，当前 MVP 暂为空
 * @param apiPermissions 可访问接口权限编码
 * @param dataScope 数据权限范围：SELF、OFFICE、DIVISION、ALL、CUSTOM
 */
@Schema(description = "当前用户权限摘要")
public record PermissionSummaryResponse(
        @Schema(description = "角色编码列表", example = "[\"ROLE_SALES_DIRECTOR\"]")
        List<String> roleList,
        @Schema(description = "可访问菜单编码", example = "[\"WORKBENCH\",\"TARGET\"]")
        List<String> menuCodes,
        @Schema(description = "可访问按钮编码，当前 MVP 暂为空", example = "[]")
        List<String> buttonCodes,
        @Schema(description = "可访问接口权限编码", example = "[\"api:auth:sms-login\"]")
        List<String> apiPermissions,
        @Schema(description = "数据权限范围", example = "SELF")
        String dataScope
) {
}
