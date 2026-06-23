package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "字典项保存请求")
public record DictItemSaveRequest(
        Long id,
        String dictCode,
        String itemCode,
        String itemName,
        Integer sortNo,
        Integer itemStatus
) {}
