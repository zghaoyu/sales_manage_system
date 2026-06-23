package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "角色保存请求")
public record RoleSaveRequest(
        @Schema(description = "角色ID，新增时为空") Long id,
        @Schema(description = "角色编码") String roleCode,
        @Schema(description = "角色名称") String roleName,
        @Schema(description = "角色类型") Integer roleType,
        @Schema(description = "兼容数据范围") Integer dataScope,
        @Schema(description = "角色状态") Integer roleStatus,
        @Schema(description = "备注") String remark
) {
}
