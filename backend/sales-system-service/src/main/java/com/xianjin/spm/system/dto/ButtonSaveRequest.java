package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按钮保存请求。
 *
 * <p>按钮本质上是 sys_menu 表中 menu_type=3 的记录，但独立 DTO 可避免前端误传 menu_type。</p>
 */
@Schema(description = "按钮保存请求")
public record ButtonSaveRequest(
        @Schema(description = "按钮 ID，为空时创建", example = "1001") Long id,
        @Schema(description = "所属菜单 ID", example = "10") Long parentId,
        @Schema(description = "按钮编码", example = "WORK_PLAN_DELETE") String menuCode,
        @Schema(description = "按钮名称", example = "删除计划") String menuName,
        @Schema(description = "权限标识", example = "btn:work-plan:delete") String permissionCode,
        @Schema(description = "排序号", example = "1") Integer sortNo,
        @Schema(description = "状态：0=禁用，1=启用", example = "1") Integer menuStatus) {
}
