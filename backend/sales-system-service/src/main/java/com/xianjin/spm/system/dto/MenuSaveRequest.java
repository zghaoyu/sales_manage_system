package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "菜单保存请求")
public record MenuSaveRequest(
        Long id,
        Long parentId,
        String menuCode,
        String menuName,
        Integer menuType,
        String path,
        String component,
        String icon,
        String permissionCode,
        Integer sortNo,
        Integer visible,
        Integer menuStatus
) {}
