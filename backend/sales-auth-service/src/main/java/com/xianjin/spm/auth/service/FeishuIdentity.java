package com.xianjin.spm.auth.service;

public record FeishuIdentity(
        String employeeNo,
        String mobile,
        String feishuUserId,
        String feishuOpenId,
        String feishuUnionId,
        boolean mock,
        String source) {
}
