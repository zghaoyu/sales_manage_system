package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "接口权限保存请求")
public record ApiPermissionSaveRequest(
        Long id,
        String apiCode,
        String apiName,
        String httpMethod,
        String apiPath,
        String permissionCode,
        Integer apiStatus
) {}
