package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 字典项响应。
 *
 * @param id 字典项 ID
 * @param dictCode 字典类型编码
 * @param dictName 字典类型名称
 * @param itemCode 字典项编码
 * @param itemName 字典项名称
 * @param sortNo 排序号
 * @param itemStatus 字典项状态：0 禁用，1 启用
 */
@Schema(description = "字典项响应")
public record DictItemResponse(
        @Schema(description = "字典项 ID", example = "1") Long id,
        @Schema(description = "字典类型编码", example = "approval_status") String dictCode,
        @Schema(description = "字典类型名称", example = "审批状态") String dictName,
        @Schema(description = "字典项编码", example = "PENDING") String itemCode,
        @Schema(description = "字典项名称", example = "待审核") String itemName,
        @Schema(description = "排序号", example = "10") Integer sortNo,
        @Schema(description = "字典项状态：0 禁用，1 启用", example = "1") Integer itemStatus
) {}
