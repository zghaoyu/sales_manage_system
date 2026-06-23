package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "事业部总监入口配置响应")
public record DivisionEntryConfigResponse(
        @Schema(description = "入口类型") String entryType,
        @Schema(description = "默认路径") String defaultPath,
        @Schema(description = "允许PC入口") Boolean pcEnabled,
        @Schema(description = "允许H5入口") Boolean h5Enabled,
        @Schema(description = "模块清单") List<String> modules
) {}
