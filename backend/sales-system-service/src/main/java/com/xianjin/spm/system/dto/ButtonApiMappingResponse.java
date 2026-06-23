package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 按钮与API权限映射关系响应。
 *
 * @param buttonCode 按钮权限标识 (btn:xxx)
 * @param buttonName 按钮名称
 * @param apiCode    API权限标识 (api:xxx)
 * @param apiName    API权限名称
 */
@Schema(description = "按钮与API权限映射关系")
public record ButtonApiMappingResponse(
        @Schema(description = "按钮权限标识", example = "btn:work-plan:create") String buttonCode,
        @Schema(description = "按钮名称", example = "新增计划") String buttonName,
        @Schema(description = "API权限标识", example = "api:process:work-plan-save") String apiCode,
        @Schema(description = "API权限名称", example = "保存工作计划") String apiName) {
}
