package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按钮权限响应。
 *
 * @param id 按钮 ID
 * @param parentId 所属菜单 ID
 * @param menuCode 按钮编码
 * @param menuName 按钮名称
 * @param permissionCode 权限标识
 * @param sortNo 排序号
 * @param menuStatus 状态：0=禁用，1=启用
 */
@Schema(description = "按钮权限节点")
public record ButtonResponse(
        @Schema(description = "按钮 ID", example = "1001") Long id,
        @Schema(description = "所属菜单 ID", example = "10") Long parentId,
        @Schema(description = "按钮编码", example = "WORK_PLAN_DELETE") String menuCode,
        @Schema(description = "按钮名称", example = "删除计划") String menuName,
        @Schema(description = "权限标识", example = "btn:work-plan:delete") String permissionCode,
        @Schema(description = "排序号", example = "1") Integer sortNo,
        @Schema(description = "状态：0=禁用，1=启用", example = "1") Integer menuStatus) {
}
