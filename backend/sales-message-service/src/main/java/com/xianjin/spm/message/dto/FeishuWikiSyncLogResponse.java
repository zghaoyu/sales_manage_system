package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书知识库同步日志响应。
 *
 * @param id 日志 ID
 * @param syncNo 同步编号
 * @param syncType 同步类型
 * @param docId 文档 ID
 * @param syncStatus 同步状态
 * @param startTime 开始时间
 * @param endTime 结束时间
 */
@Schema(description = "飞书知识库同步日志响应")
public record FeishuWikiSyncLogResponse(
        @Schema(description = "同步日志 ID", example = "1")
        Long id,

        @Schema(description = "同步编号", example = "FWS202606170001")
        String syncNo,

        @Schema(description = "同步类型：PUSH_DOC、PULL_DOC、SYNC_SPACE、VECTORIZE", example = "PUSH_DOC")
        String syncType,

        @Schema(description = "文档 ID", example = "1")
        Long docId,

        @Schema(description = "同步状态：0执行中，1成功，2失败", example = "1")
        Integer syncStatus,

        @Schema(description = "开始时间", example = "2026-06-17 10:00:00")
        String startTime,

        @Schema(description = "结束时间", example = "2026-06-17 10:00:02")
        String endTime) {
}
