package com.xianjin.spm.org.feishu;

import java.util.List;

public record FeishuContactUser(
        String userId,
        String openId,
        String unionId,
        String name,
        String email,
        String mobile,
        Integer gender,
        Integer userStatus,
        List<String> departmentIds,
        String leaderUserId,
        String employeeNo,
        String jobTitle
) {
}
