package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 角色响应。
 *
 * @param id 角色 ID
 * @param roleCode 角色编码
 * @param roleName 角色名称
 * @param roleType 角色类型：1 系统，2 业务，3 管理
 * @param dataScope 数据权限范围：1 本人，2 本办事处，3 本事业部，4 全部，5 自定义，6 营销管理部
 * @param roleStatus 角色状态：0 禁用，1 启用
 * @param remark 备注
 */
@Schema(description = "角色响应")
public record RoleResponse(
        @Schema(description = "角色 ID", example = "6")
        Long id,
        @Schema(description = "角色编码", example = "ROLE_SALES_DIRECTOR")
        String roleCode,
        @Schema(description = "角色名称", example = "销售主任")
        String roleName,
        @Schema(description = "角色类型：1 系统，2 业务，3 管理", example = "2")
        Integer roleType,
        @Schema(description = "数据权限范围：1 本人，2 本办事处，3 本事业部，4 全部，5 自定义", example = "1")
        Integer dataScope,
        @Schema(description = "角色状态：0 禁用，1 启用", example = "1")
        Integer roleStatus,
        @Schema(description = "备注", example = "销售主任填报权限")
        String remark
) {
}
