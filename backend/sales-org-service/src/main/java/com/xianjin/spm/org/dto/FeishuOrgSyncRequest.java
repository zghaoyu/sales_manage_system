package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "飞书组织同步请求")
public record FeishuOrgSyncRequest(
        @Schema(description = "飞书部门列表")
        List<FeishuDeptSyncRequest> departments,
        @Schema(description = "飞书用户列表")
        List<FeishuUserSyncRequest> users
) {
}
