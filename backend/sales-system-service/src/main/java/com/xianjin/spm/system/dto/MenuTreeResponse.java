package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 菜单树节点响应。
 *
 * @param id 菜单 ID
 * @param parentId 父级菜单 ID，0 表示根
 * @param menuCode 菜单编码
 * @param menuName 菜单名称
 * @param menuType 菜单类型：1=目录，2=菜单，3=按钮
 * @param path 路由地址
 * @param component 前端组件路径
 * @param icon 图标
 * @param permissionCode 权限标识
 * @param sortNo 排序号
 * @param visible 是否显示：0 隐藏，1 显示
 * @param menuStatus 菜单状态：0 禁用，1 启用
 * @param children 子节点
 */
@Schema(description = "菜单树节点")
public record MenuTreeResponse(
        @Schema(description = "菜单 ID", example = "10") Long id,
        @Schema(description = "父级菜单 ID，0 表示根", example = "0") Long parentId,
        @Schema(description = "菜单编码", example = "TARGET") String menuCode,
        @Schema(description = "菜单名称", example = "指标目标") String menuName,
        @Schema(description = "菜单类型：1=目录，2=菜单，3=按钮", example = "1") Integer menuType,
        @Schema(description = "路由地址", example = "/target") String path,
        @Schema(description = "前端组件路径", example = "Layout") String component,
        @Schema(description = "图标", example = "ep-aim") String icon,
        @Schema(description = "权限标识", example = "target:view") String permissionCode,
        @Schema(description = "排序号", example = "10") Integer sortNo,
        @Schema(description = "是否显示：0 隐藏，1 显示", example = "1") Integer visible,
        @Schema(description = "菜单状态：0 禁用，1 启用", example = "1") Integer menuStatus,
        @Schema(description = "子节点") List<MenuTreeResponse> children
) {}
