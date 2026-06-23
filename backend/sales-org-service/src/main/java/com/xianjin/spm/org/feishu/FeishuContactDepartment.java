package com.xianjin.spm.org.feishu;

public record FeishuContactDepartment(
        String openDepartmentId,
        String departmentId,
        String parentDepartmentId,
        String name,
        String leaderUserId,
        boolean deleted,
        Integer order
) {
}
