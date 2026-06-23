package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 角色按钮授权请求。
 */
@Schema(description = "角色按钮授权请求")
public record RoleButtonAssignRequest(
        @Schema(description = "角色 ID", example = "1") Long roleId,
        @Schema(description = "按钮菜单 ID 列表", example = "[1001, 1002]") List<Long> buttonIds) {
}
