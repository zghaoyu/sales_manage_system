package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "系统参数保存请求")
public record SysConfigSaveRequest(
        Long id,
        String configKey,
        String configValue,
        String configDesc,
        Integer configStatus
) {}
