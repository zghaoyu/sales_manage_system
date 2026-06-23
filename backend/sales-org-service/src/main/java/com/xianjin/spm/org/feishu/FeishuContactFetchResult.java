package com.xianjin.spm.org.feishu;

import java.util.List;

public record FeishuContactFetchResult(
        String mode,
        List<FeishuContactDepartment> departments,
        List<FeishuContactUser> users,
        List<String> failureReasons
) {
}
