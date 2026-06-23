package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "系统组织部门节点")
public record SystemOrgDeptResponse(
        Long id,
        String deptCode,
        String deptName,
        Long parentId,
        Integer deptType,
        Long leaderUserId,
        Integer sortNo,
        Integer deptStatus,
        String sourceType,
        String feishuDeptId,
        String parentFeishuDeptId,
        String syncStatus,
        LocalDateTime lastSyncTime,
        Integer childCount,
        List<SystemOrgDeptResponse> children
) {
}
