package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 接口权限响应。
 *
 * @param id 接口权限 ID
 * @param apiCode 接口编码
 * @param apiName 接口名称
 * @param httpMethod HTTP 方法
 * @param apiPath 接口路径
 * @param permissionCode 权限标识
 * @param apiStatus 接口状态：0 禁用，1 启用
 */
@Schema(description = "接口权限响应")
public record ApiPermissionResponse(
        @Schema(description = "接口权限 ID", example = "100") Long id,
        @Schema(description = "接口编码", example = "TARGET_MONTHLY_LIST") String apiCode,
        @Schema(description = "接口名称", example = "查询月度目标列表") String apiName,
        @Schema(description = "HTTP 方法", example = "GET") String httpMethod,
        @Schema(description = "接口路径", example = "/api/v1/target/monthly/list") String apiPath,
        @Schema(description = "权限标识", example = "target:monthly:list") String permissionCode,
        @Schema(description = "接口状态：0 禁用，1 启用", example = "1") Integer apiStatus
) {}
