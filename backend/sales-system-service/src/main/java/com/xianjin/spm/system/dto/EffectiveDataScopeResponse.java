package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "用户有效数据权限")
public record EffectiveDataScopeResponse(
        Long userId,
        Boolean allData,
        List<String> scopeTypes,
        List<Long> visibleDeptIds,
        List<Long> visibleUserIds
) {
}
