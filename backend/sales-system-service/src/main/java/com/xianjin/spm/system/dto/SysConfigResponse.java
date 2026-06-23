package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 系统参数配置响应。
 *
 * @param id 参数 ID
 * @param configKey 参数键
 * @param configValue 参数值
 * @param configDesc 参数说明
 * @param configStatus 参数状态：0 禁用，1 启用
 */
@Schema(description = "系统参数配置响应")
public record SysConfigResponse(
        @Schema(description = "参数 ID", example = "1") Long id,
        @Schema(description = "参数键", example = "process.daily.deadline") String configKey,
        @Schema(description = "参数值", example = "20:00") String configValue,
        @Schema(description = "参数说明", example = "工作日报截止时间") String configDesc,
        @Schema(description = "参数状态：0 禁用，1 启用", example = "1") Integer configStatus
) {}
