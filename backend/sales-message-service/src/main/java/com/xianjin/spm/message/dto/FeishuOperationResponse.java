package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书集成占位操作结果。
 *
 * @param operation 操作编码
 * @param success 是否成功
 * @param mock 是否 mock 模式
 * @param externalId 外部飞书对象 ID 占位
 * @param message 结果说明
 */
@Schema(description = "飞书集成操作结果")
public record FeishuOperationResponse(
        @Schema(description = "操作编码", example = "APPROVAL_DEFINITION_SYNC")
        String operation,

        @Schema(description = "是否成功", example = "true")
        boolean success,

        @Schema(description = "是否 mock 模式", example = "true")
        boolean mock,

        @Schema(description = "飞书侧对象 ID 或 Code 占位", example = "mock-feishu-id")
        String externalId,

        @Schema(description = "结果说明", example = "mock operation accepted")
        String message) {
}
